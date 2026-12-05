package com.grantcompliance.portal.validation;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable input to every rule. submittedOn is supplied by the caller so rules never read a clock.
 *
 * <p>behavior_id: FR-003 / NFR-001 | source: BRD section 6 FR-003, NFR-001 | confidence: derived.
 */
public record ValidationContext(
        BigDecimal amount, String organization, String purpose, String donor, LocalDate submittedOn) {
}
