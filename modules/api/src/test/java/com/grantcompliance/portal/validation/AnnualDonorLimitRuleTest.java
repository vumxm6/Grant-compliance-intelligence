package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grantcompliance.portal.config.RulesProperties;
import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import com.grantcompliance.portal.support.Fixtures;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** BR-004 annual donor limit (calendar year, ASSUMPTION-001). Cases TC-API-008, 009, 010. Layer api. */
class AnnualDonorLimitRuleTest {

    private final GrantSubmissionQueryRepository repository = mock(GrantSubmissionQueryRepository.class);
    private final AnnualDonorLimitRule rule = new AnnualDonorLimitRule(repository, new RulesProperties());

    private void priorApproved(BigDecimal total) {
        when(repository.sumAmountByDonorAndOutcomeBetween(any(), any(), any(), any())).thenReturn(total);
    }

    @Test
    @DisplayName("TC-API-008 prior approved 400000 plus 100000 equals 500000 passes BR-004")
    void tcApi008ExactlyAtLimitPasses() {
        priorApproved(new BigDecimal("400000"));

        RuleResult result = rule.evaluate(Fixtures.context("100000", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(result.ruleId()).isEqualTo("BR-004");
        assertThat(result.passed()).isTrue();
        assertThat(result.detail()).isEmpty();
        verify(repository).sumAmountByDonorAndOutcomeBetween(
                eq("test-admin"), eq("Approved"), eq(LocalDate.of(2026, 1, 1)), eq(LocalDate.of(2027, 1, 1)));
    }

    @Test
    @DisplayName("TC-API-009 prior approved 400000 plus 100001 fails BR-004")
    void tcApi009OverLimitFails() {
        priorApproved(new BigDecimal("400000"));

        RuleResult result = rule.evaluate(Fixtures.context("100001", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(result.passed()).isFalse();
        assertThat(result.detail()).isEqualTo("Annual donor limit of 500000 would be exceeded");
    }

    @Test
    @DisplayName("TC-API-010 no prior grants (null sum) passes BR-004")
    void tcApi010NoPriorGrantsPasses() {
        priorApproved(null);

        RuleResult result = rule.evaluate(Fixtures.context("20000", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(result.ruleId()).isEqualTo("BR-004");
        assertThat(result.passed()).isTrue();
    }
}
