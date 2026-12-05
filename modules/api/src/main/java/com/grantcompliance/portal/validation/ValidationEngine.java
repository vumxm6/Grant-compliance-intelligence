package com.grantcompliance.portal.validation;

import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Evaluates every registered rule (no short-circuit) and derives the outcome from rule results
 * alone: APPROVED iff all rules passed. Deterministic: no clock, AI or randomness. This package
 * must not depend on the ai package (NFR-001).
 *
 * <p>behavior_id: FR-003 / FR-004 / FR-005 / BR-005 / BR-006 / NFR-001 | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6 | confidence: explicit.
 */
@Component
public class ValidationEngine {

    private final List<ValidationRule> rules;

    public ValidationEngine(List<ValidationRule> rules) {
        this.rules = rules.stream().sorted(Comparator.comparing(ValidationRule::id)).toList();
    }

    public ValidationOutcome validate(ValidationContext context) {
        List<RuleResult> results = rules.stream().map(rule -> rule.evaluate(context)).toList();
        boolean allPassed = results.stream().allMatch(RuleResult::passed);
        return new ValidationOutcome(allPassed ? Outcome.APPROVED : Outcome.REJECTED, results);
    }
}
