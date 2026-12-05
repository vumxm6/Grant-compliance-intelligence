package com.grantcompliance.portal.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import com.grantcompliance.portal.support.Fixtures;
import com.grantcompliance.portal.validation.AnnualDonorLimitRule;
import com.grantcompliance.portal.validation.RuleResult;
import java.io.IOException;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

/**
 * NFR-002 / BR-004: the shipped application.yml gives an annual limit of 500000 with no override.
 * Case TC-API-067. Layer api. The yml is bound directly, so no environment variable or system property can leak in.
 */
class AnnualLimitYamlDefaultTest {

    // TC-API-067 | NFR-002, BR-004, AC-010 | BRD NFR-002, BR-004
    @Test
    @DisplayName("TC-API-067 annual limit bound from application.yml is 500000: 500000 total passes, 500001 fails")
    void tcApi067AnnualLimitDefaultsTo500000() throws IOException {
        MutablePropertySources sources = new MutablePropertySources();
        for (PropertySource<?> source : new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"))) {
            sources.addLast(source);
        }
        RulesProperties properties = new Binder(ConfigurationPropertySources.from(sources))
                .bind("grantcompliance.rules", Bindable.of(RulesProperties.class))
                .orElseThrow(() -> new AssertionError("grantcompliance.rules is not bound from application.yml"));

        assertThat(properties.getAnnualDonorLimit()).isEqualByComparingTo(new BigDecimal("500000"));

        GrantSubmissionQueryRepository repository = mock(GrantSubmissionQueryRepository.class);
        when(repository.sumAmountByDonorAndOutcomeBetween(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("475000"));
        AnnualDonorLimitRule rule = new AnnualDonorLimitRule(repository, properties);

        RuleResult atLimit = rule.evaluate(Fixtures.context("25000", Fixtures.RED_CROSS, Fixtures.RELIEF));
        RuleResult overLimit = rule.evaluate(Fixtures.context("25001", Fixtures.RED_CROSS, Fixtures.RELIEF));

        assertThat(atLimit.passed()).isTrue();
        assertThat(overLimit.passed()).isFalse();
        assertThat(overLimit.detail()).isEqualTo("Annual donor limit of 500000 would be exceeded");
    }
}
