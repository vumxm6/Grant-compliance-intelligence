package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.ai.RiskLevel;
import com.grantcompliance.portal.support.Fixtures;
import com.grantcompliance.portal.support.ScriptedAiGateway;
import com.grantcompliance.portal.validation.Outcome;
import com.grantcompliance.portal.validation.RuleResult;
import com.grantcompliance.portal.validation.ValidationContext;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RiskAssessmentService (FR-006, BR-010, BR-006). Cases TC-API-020..023. Layer api. */
class RiskAssessmentServiceTest {

    private static final List<RuleResult> BR_001_FAILURE =
            List.of(new RuleResult("BR-001", false, "Grant amount must be less than or equal to 25000"));

    @Test
    @DisplayName("TC-API-020 Approved => Low even if the AI would say High, gateway not called")
    void tcApi020ApprovedIsAlwaysLow() {
        ScriptedAiGateway gateway = ScriptedAiGateway.returning(RiskLevel.HIGH);
        RiskAssessmentService service = new RiskAssessmentService(gateway, Fixtures.rulesProperties());
        ValidationContext context = Fixtures.context("15000", Fixtures.RED_CROSS, Fixtures.RELIEF);

        Optional<RiskLevel> risk = service.assess(Outcome.APPROVED, context, List.of());

        assertThat(risk).contains(RiskLevel.LOW);
        assertThat(gateway.riskCalls()).isZero();
    }

    @Test
    @DisplayName("TC-API-021 Rejected + AI High => High, gateway receives the failed rule ids")
    void tcApi021RejectedWithAiHighIsHigh() {
        ScriptedAiGateway gateway = ScriptedAiGateway.returning(RiskLevel.HIGH);
        RiskAssessmentService service = new RiskAssessmentService(gateway, Fixtures.rulesProperties());
        ValidationContext context = Fixtures.context("30000", Fixtures.RED_CROSS, "disaster relief");

        Optional<RiskLevel> risk = service.assess(Outcome.REJECTED, context, BR_001_FAILURE);

        assertThat(risk).contains(RiskLevel.HIGH);
        assertThat(gateway.riskCalls()).isEqualTo(1);
        assertThat(gateway.riskInputs().get(0).failedRuleIds()).containsExactly("BR-001");
    }

    @Test
    @DisplayName("TC-API-022 Rejected + politics keyword => High without calling the AI")
    void tcApi022PoliticsKeywordIsHighWithoutAi() {
        ScriptedAiGateway gateway = ScriptedAiGateway.returning(RiskLevel.LOW);
        RiskAssessmentService service = new RiskAssessmentService(gateway, Fixtures.rulesProperties());
        ValidationContext context = Fixtures.context("15000", Fixtures.RED_CROSS, "Politics fundraising event");
        List<RuleResult> failed = List.of(new RuleResult("BR-003", false, "Grants may not fund political activities"));

        Optional<RiskLevel> risk = service.assess(Outcome.REJECTED, context, failed);

        assertThat(risk).contains(RiskLevel.HIGH);
        assertThat(gateway.riskCalls()).isZero();
    }

    @Test
    @DisplayName("TC-API-023 Rejected + AI unavailable => risk absent, no exception")
    void tcApi023AiUnavailableLeavesRiskAbsent() {
        ScriptedAiGateway gateway = ScriptedAiGateway.unavailable();
        RiskAssessmentService service = new RiskAssessmentService(gateway, Fixtures.rulesProperties());
        ValidationContext context = Fixtures.context("30000", Fixtures.RED_CROSS, "disaster relief");

        Optional<RiskLevel> risk = service.assess(Outcome.REJECTED, context, BR_001_FAILURE);

        assertThat(risk).isEmpty();
        assertThat(gateway.riskCalls()).isEqualTo(1);
    }
}
