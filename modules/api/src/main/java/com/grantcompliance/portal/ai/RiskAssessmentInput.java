package com.grantcompliance.portal.ai;

import java.math.BigDecimal;
import java.util.List;

/**
 * Input to risk assessment. behavior_id: FR-006 | source: BRD section 6 FR-006 | confidence:
 * derived.
 */
public record RiskAssessmentInput(
        BigDecimal amount, String organization, String purpose, List<String> failedRuleIds) {
}
