package com.grantcompliance.portal.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Config and bridge supporting tests (NFR-002 limit default, ASSUMPTION-S1-04/05 defaults, ApplicationBeans guard). */
class ConfigDefaultsTest {

    @Test
    @DisplayName("NFR-002 supporting: defaults are limit 500000, keywords [Politics], mock organizations [Red Cross]")
    void defaults() {
        assertThat(new RulesProperties().getAnnualDonorLimit()).isEqualByComparingTo(new BigDecimal("500000"));
        assertThat(new RulesProperties().getPoliticalKeywords()).containsExactly("Politics");
        assertThat(new GuideStarMockProperties().getOrganizations()).containsExactly("Red Cross");
    }

    @Test
    @DisplayName("ASSUMPTION-API-09 supporting: production clock is UTC")
    void productionClockIsUtc() {
        assertThat(new ClockConfig().clock().getZone().getId()).isEqualTo("Z");
    }

    @Test
    @DisplayName("ASSUMPTION-API-11 supporting: UuidIdGenerator returns distinct non-blank ids")
    void uuidIdGeneratorProducesDistinctIds() {
        UuidIdGenerator generator = new UuidIdGenerator();
        String first = generator.next();
        String second = generator.next();

        assertThat(first).isNotBlank().isNotEqualTo(second);
        assertThat(first).hasSize(36);
    }

    @Test
    @DisplayName("ApplicationBeans supporting: get without a context fails with IllegalStateException")
    void applicationBeansWithoutContextFails() {
        ApplicationBeans.setContext(null);

        assertThatThrownBy(() -> ApplicationBeans.get(String.class)).isInstanceOf(IllegalStateException.class);
    }
}
