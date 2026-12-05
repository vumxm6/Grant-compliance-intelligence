package com.grantcompliance.portal.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the injectable clock used for submission dates.
 *
 * <p>behavior_id: BR-004 (calendar year) | source: design contract ASSUMPTION-API-09 (UTC, refines
 * ASSUMPTION-001) | confidence: assumption.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
