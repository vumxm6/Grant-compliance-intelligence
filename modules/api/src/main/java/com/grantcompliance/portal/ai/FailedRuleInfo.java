package com.grantcompliance.portal.ai;

/**
 * A failed rule id with its detail, input to rejection explanation. behavior_id: FR-007 / AC-004 |
 * source: BRD section 6 FR-007 | confidence: derived.
 */
public record FailedRuleInfo(String ruleId, String detail) {
}
