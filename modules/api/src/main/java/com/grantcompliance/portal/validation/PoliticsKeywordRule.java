package com.grantcompliance.portal.validation;

import com.grantcompliance.portal.config.RulesProperties;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * BR-003: grants may not fund political activities. Detected as a case-insensitive substring match
 * of a configured keyword in the purpose.
 *
 * <p>behavior_id: BR-003 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6
 * BR-003, AC-013; ASSUMPTION-S1-05 (keyword matching) | confidence: explicit (rule), assumption
 * (matching).
 */
@Component
public class PoliticsKeywordRule implements ValidationRule {

    public static final String RULE_ID = "BR-003";

    private final RulesProperties properties;

    public PoliticsKeywordRule(RulesProperties properties) {
        this.properties = properties;
    }

    @Override
    public String id() {
        return RULE_ID;
    }

    @Override
    public RuleResult evaluate(ValidationContext context) {
        String purpose = context.purpose();
        if (purpose != null) {
            String lowered = purpose.toLowerCase(Locale.ROOT);
            for (String keyword : properties.getPoliticalKeywords()) {
                if (keyword != null && !keyword.isBlank()
                        && lowered.contains(keyword.toLowerCase(Locale.ROOT))) {
                    return new RuleResult(RULE_ID, false, "Grants may not fund political activities");
                }
            }
        }
        return new RuleResult(RULE_ID, true, "");
    }
}
