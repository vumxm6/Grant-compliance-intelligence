package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.support.Fixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** BR-001 amount limit. Cases TC-API-001 and TC-API-002. Layer api. */
class AmountLimitRuleTest {

    private final AmountLimitRule rule = new AmountLimitRule();

    @Test
    @DisplayName("TC-API-001 amount exactly 25000 passes BR-001")
    void tcApi001AmountExactlyAtLimitPasses() {
        RuleResult result = rule.evaluate(Fixtures.context("25000", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(result.ruleId()).isEqualTo("BR-001");
        assertThat(result.passed()).isTrue();
        assertThat(result.detail()).isEmpty();
    }

    @Test
    @DisplayName("TC-API-002 amount 25000.01 fails BR-001")
    void tcApi002AmountJustOverLimitFails() {
        RuleResult result = rule.evaluate(Fixtures.context("25000.01", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(result.ruleId()).isEqualTo("BR-001");
        assertThat(result.passed()).isFalse();
        assertThat(result.detail()).isEqualTo("Grant amount must be less than or equal to 25000");
    }
}
