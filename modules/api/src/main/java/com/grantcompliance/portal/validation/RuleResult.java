package com.grantcompliance.portal.validation;

/**
 * Result of one rule; detail is empty when the rule passed.
 *
 * <p>behavior_id: FR-005 / AC-003 (failed rules listed with ids) | source: BRD section 6 FR-005 |
 * confidence: derived.
 */
public record RuleResult(String ruleId, boolean passed, String detail) {
}
