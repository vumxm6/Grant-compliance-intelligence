package com.grantcompliance.portal.support;

import com.grantcompliance.portal.config.IdGenerator;
import java.util.concurrent.atomic.AtomicInteger;

/** Test fake: deterministic ids prefix1, prefix2, and so on (no random source). */
public final class SequenceIdGenerator implements IdGenerator {

    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger();

    public SequenceIdGenerator(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public String next() {
        return prefix + counter.incrementAndGet();
    }
}
