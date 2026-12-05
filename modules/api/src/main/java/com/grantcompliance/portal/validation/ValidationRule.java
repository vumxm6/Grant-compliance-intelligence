package com.grantcompliance.portal.validation;

/**
 * One deterministic business rule. Implementations must not use AI, clocks or randomness.
 *
 * <p>behavior_id: FR-003 / NFR-001 | source: BRD section 6 FR-003, NFR-001; stack-conventions.md
 * (ValidationRule hooks) | confidence: derived.
 */
public interface ValidationRule {

    /** Rule identifier such as "BR-001". */
    String id();

    RuleResult evaluate(ValidationContext context);
}
