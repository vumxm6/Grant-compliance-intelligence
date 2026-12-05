package com.grantcompliance.portal.validation;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * BR-001: grant amount must be less than or equal to 25000. The limit is fixed, not configurable
 * (BR-005).
 *
 * <p>behavior_id: BR-001 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6
 * BR-001, BR-005, AC-007 | confidence: explicit.
 */
@Component
public class AmountLimitRule implements ValidationRule {

    public static final String RULE_ID = "BR-001";
    static final BigDecimal MAX = new BigDecimal("25000");

    @Override
    public String id() {
        return RULE_ID;
    }

    @Override
    public RuleResult evaluate(ValidationContext context) {
        BigDecimal amount = context.amount();
        if (amount != null && amount.compareTo(MAX) <= 0) {
            return new RuleResult(RULE_ID, true, "");
        }
        return new RuleResult(RULE_ID, false, "Grant amount must be less than or equal to 25000");
    }
}
