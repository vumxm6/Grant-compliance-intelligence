package com.grantcompliance.portal.validation;

import java.util.List;

/**
 * Overall result: outcome plus every rule result (in rule-id order).
 *
 * <p>behavior_id: FR-003 / FR-004 / FR-005 / BR-005 | source: BRD section 6 | confidence: explicit.
 */
public record ValidationOutcome(Outcome outcome, List<RuleResult> results) {

    public ValidationOutcome {
        results = List.copyOf(results);
    }

    /** Results of rules that did not pass. */
    public List<RuleResult> failedRules() {
        return results.stream().filter(result -> !result.passed()).toList();
    }

    /** Ids of every rule that was evaluated (passed or failed). */
    public List<String> appliedRuleIds() {
        return results.stream().map(RuleResult::ruleId).toList();
    }
}
