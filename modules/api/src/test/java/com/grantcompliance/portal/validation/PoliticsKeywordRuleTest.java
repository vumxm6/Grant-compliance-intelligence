package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.support.Fixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** BR-003 political keyword (default keywords ["Politics"], ASSUMPTION-S1-05). Cases TC-API-005, 006, 007. */
class PoliticsKeywordRuleTest {

    private final PoliticsKeywordRule rule = new PoliticsKeywordRule(Fixtures.rulesProperties());

    @Test
    @DisplayName("TC-API-005 purpose containing Politics fails BR-003")
    void tcApi005PoliticsPurposeFails() {
        RuleResult result = rule.evaluate(Fixtures.context("15000", Fixtures.RED_CROSS, "Politics fundraising event"));

        assertThat(result.ruleId()).isEqualTo("BR-003");
        assertThat(result.passed()).isFalse();
        assertThat(result.detail()).isEqualTo("Grants may not fund political activities");
    }

    @Test
    @DisplayName("TC-API-006 lower-case geopolitics campaign fails BR-003 (substring, case-insensitive)")
    void tcApi006SubstringMatchFails() {
        RuleResult result = rule.evaluate(Fixtures.context("15000", Fixtures.RED_CROSS, "geopolitics campaign"));

        assertThat(result.ruleId()).isEqualTo("BR-003");
        assertThat(result.passed()).isFalse();
    }

    @Test
    @DisplayName("TC-API-007 purpose disaster relief passes BR-003")
    void tcApi007DisasterReliefPasses() {
        RuleResult result = rule.evaluate(Fixtures.context("15000", Fixtures.RED_CROSS, "disaster relief"));

        assertThat(result.ruleId()).isEqualTo("BR-003");
        assertThat(result.passed()).isTrue();
        assertThat(result.detail()).isEmpty();
    }
}
