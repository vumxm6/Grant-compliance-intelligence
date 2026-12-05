package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import com.grantcompliance.portal.support.Fixtures;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** ValidationEngine (FR-003, FR-004, FR-005, BR-005, BR-006, NFR-001). Cases TC-API-014..017. Layer api. */
class ValidationEngineTest {

    private static ValidationEngine engineWithPrior(BigDecimal prior) {
        GrantSubmissionQueryRepository repository = mock(GrantSubmissionQueryRepository.class);
        when(repository.sumAmountByDonorAndOutcomeBetween(any(), any(), any(), any())).thenReturn(prior);
        return Fixtures.engine(repository);
    }

    @Test
    @DisplayName("TC-API-014 all rules pass => Approved")
    void tcApi014AllRulesPassApproves() {
        ValidationOutcome outcome =
                engineWithPrior(null).validate(Fixtures.context("15000", "Red Cross", "disaster relief"));

        assertThat(outcome.outcome()).isEqualTo(Outcome.APPROVED);
        assertThat(outcome.outcome().label()).isEqualTo("Approved");
        assertThat(outcome.results()).hasSize(4).allMatch(RuleResult::passed);
        assertThat(outcome.appliedRuleIds()).containsExactly("BR-001", "BR-002", "BR-003", "BR-004");
    }

    @Test
    @DisplayName("TC-API-015 failing rule => Rejected with rule id and detail")
    void tcApi015FailingRuleRejects() {
        ValidationOutcome outcome =
                engineWithPrior(null).validate(Fixtures.context("30000", "Red Cross", "disaster relief"));

        assertThat(outcome.outcome().label()).isEqualTo("Rejected");
        assertThat(outcome.failedRules()).hasSize(1);
        assertThat(outcome.failedRules().get(0).ruleId()).isEqualTo("BR-001");
        assertThat(outcome.failedRules().get(0).detail()).isEqualTo("Grant amount must be less than or equal to 25000");
    }

    @Test
    @DisplayName("TC-API-016 all four rules evaluated even when the first fails (no short-circuit)")
    void tcApi016AllRulesEvaluatedWhenFirstFails() {
        ValidationOutcome outcome = engineWithPrior(new BigDecimal("480000"))
                .validate(Fixtures.context("30000", "Unknown Charity", "Politics rally"));

        assertThat(outcome.results()).hasSize(4);
        assertThat(outcome.appliedRuleIds()).containsExactly("BR-001", "BR-002", "BR-003", "BR-004");
        assertThat(outcome.failedRules()).extracting(RuleResult::ruleId)
                .containsExactly("BR-001", "BR-002", "BR-003", "BR-004");
        assertThat(outcome.outcome().label()).isEqualTo("Rejected");
    }

    @Test
    @DisplayName("TC-API-017 same input twice => identical outcome and results")
    void tcApi017SameInputSameResult() {
        ValidationEngine engine = engineWithPrior(null);
        ValidationContext context = Fixtures.context("30000", "Unknown Charity", "disaster relief");

        ValidationOutcome first = engine.validate(context);
        ValidationOutcome second = engine.validate(context);

        assertThat(second).isEqualTo(first);
        assertThat(second.outcome().label()).isEqualTo(first.outcome().label());
        assertThat(second.results()).isEqualTo(first.results());
    }
}
