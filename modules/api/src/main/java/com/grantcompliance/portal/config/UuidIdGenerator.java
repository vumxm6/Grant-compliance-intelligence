package com.grantcompliance.portal.config;

import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Production id generator: random UUID strings.
 *
 * <p>behavior_id: BR-009 | source: design contract ASSUMPTION-API-11 | confidence: assumption.
 */
@Component
public class UuidIdGenerator implements IdGenerator {

    @Override
    public String next() {
        return UUID.randomUUID().toString();
    }
}
