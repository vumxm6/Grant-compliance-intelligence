package com.grantcompliance.portal.service;

import org.junit.jupiter.api.Test;

/** Story S1-API. One method per service situation. */
class GrantSubmissionServiceTest {


    /** TC-API-033 positive BR-009 expected persisted row outcome Approved, rulesApplied BR-001,BR-002,BR-003,BR-004, failedRules empty */
    @Test
    void tc_api_033_approved_submission_persisted() {
        // path: GrantSubmissionService.create (in-memory repository)
        // input: amount 15000, organization Red Cross, purpose disaster relief
        // === AGENT-OWNED TEST ===
        // TC-API-033
        com.grantcompliance.portal.entity.GrantSubmissionEntity row =
                com.grantcompliance.portal.support.RegistryScenarios.createAndLoadRow("15000");
        org.assertj.core.api.Assertions.assertThat(row.getId()).isEqualTo("id-1");
        org.assertj.core.api.Assertions.assertThat(row.getOutcome()).isEqualTo("Approved");
        org.assertj.core.api.Assertions.assertThat(row.getRulesApplied()).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        org.assertj.core.api.Assertions.assertThat(row.getFailedRules()).isEmpty();
        org.assertj.core.api.Assertions.assertThat(row.getDonorUsername()).isEqualTo("test-admin");
        org.assertj.core.api.Assertions.assertThat(row.getSubmittedOn()).isEqualTo(java.time.LocalDate.of(2026, 12, 4));
        // === END AGENT-OWNED TEST ===
    }


    /** TC-API-034 positive BR-009 expected persisted row outcome Rejected, failedRules BR-001, failedRuleDetails amount limit text */
    @Test
    void tc_api_034_rejected_submission_persisted() {
        // path: GrantSubmissionService.create (in-memory repository)
        // input: amount 30000, organization Red Cross, purpose disaster relief
        // === AGENT-OWNED TEST ===
        // TC-API-034
        com.grantcompliance.portal.entity.GrantSubmissionEntity row =
                com.grantcompliance.portal.support.RegistryScenarios.createAndLoadRow("30000");
        org.assertj.core.api.Assertions.assertThat(row.getId()).isEqualTo("id-1");
        org.assertj.core.api.Assertions.assertThat(row.getOutcome()).isEqualTo("Rejected");
        org.assertj.core.api.Assertions.assertThat(row.getFailedRules()).isEqualTo("BR-001");
        org.assertj.core.api.Assertions.assertThat(row.getFailedRuleDetails())
                .isEqualTo("Grant amount must be less than or equal to 25000");
        org.assertj.core.api.Assertions.assertThat(row.getRulesApplied()).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        // === END AGENT-OWNED TEST ===
    }

}
