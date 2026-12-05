package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.support.Fixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** BR-002 approved organization (mock GuideStar list ["Red Cross"], ASSUMPTION-S1-04). Cases TC-API-003, 004, 045. */
class ApprovedOrganizationRuleTest {

    private final ApprovedOrganizationRule rule = new ApprovedOrganizationRule(Fixtures.guideStar());

    @Test
    @DisplayName("TC-API-003 listed organization Red Cross passes BR-002")
    void tcApi003ListedOrganizationPasses() {
        RuleResult result = rule.evaluate(Fixtures.context("15000", "Red Cross", Fixtures.RELIEF));

        assertThat(result.ruleId()).isEqualTo("BR-002");
        assertThat(result.passed()).isTrue();
        assertThat(result.detail()).isEmpty();
    }

    @Test
    @DisplayName("TC-API-004 unlisted organization fails BR-002")
    void tcApi004UnlistedOrganizationFails() {
        RuleResult result = rule.evaluate(Fixtures.context("15000", "Unknown Charity", Fixtures.RELIEF));

        assertThat(result.passed()).isFalse();
        assertThat(result.detail()).isEqualTo("Only approved organizations may receive grants");
    }

    @Test
    @DisplayName("TC-API-045 organization match is exact (case and leading space)")
    void tcApi045OrganizationMatchIsExact() {
        RuleResult lowerCase = rule.evaluate(Fixtures.context("15000", "red cross", Fixtures.RELIEF));
        RuleResult leadingSpace = rule.evaluate(Fixtures.context("15000", " Red Cross", Fixtures.RELIEF));

        assertThat(lowerCase.ruleId()).isEqualTo("BR-002");
        assertThat(lowerCase.passed()).isFalse();
        assertThat(leadingSpace.ruleId()).isEqualTo("BR-002");
        assertThat(leadingSpace.passed()).isFalse();
    }
}
