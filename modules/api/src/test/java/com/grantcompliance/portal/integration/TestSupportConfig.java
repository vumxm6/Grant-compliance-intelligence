package com.grantcompliance.portal.integration;

import com.grantcompliance.portal.support.MutableClock;
import com.grantcompliance.portal.support.SequenceIdGenerator;
import java.time.Instant;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Test-only beans: a movable fixed clock (UTC) and sequential ids replace the production Clock and UuidIdGenerator. */
@TestConfiguration
public class TestSupportConfig {

    public static final Instant DEFAULT_INSTANT = Instant.parse("2026-12-04T10:00:00Z");

    @Bean
    @Primary
    public MutableClock testClock() {
        return new MutableClock(DEFAULT_INSTANT);
    }

    @Bean
    @Primary
    public SequenceIdGenerator testIds() {
        return new SequenceIdGenerator("it-id-");
    }
}
