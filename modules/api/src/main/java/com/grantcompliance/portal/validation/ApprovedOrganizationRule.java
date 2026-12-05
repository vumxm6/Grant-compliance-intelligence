package com.grantcompliance.portal.validation;

import com.grantcompliance.portal.guidestar.GuideStarClient;
import org.springframework.stereotype.Component;

/**
 * BR-002: only approved organizations may receive grants (GuideStar lookup, mocked in S1).
 *
 * <p>behavior_id: BR-002 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6
 * BR-002; ASSUMPTION-S1-04 | confidence: explicit (rule), assumption (mock list).
 */
@Component
public class ApprovedOrganizationRule implements ValidationRule {

    public static final String RULE_ID = "BR-002";

    private final GuideStarClient guideStarClient;

    public ApprovedOrganizationRule(GuideStarClient guideStarClient) {
        this.guideStarClient = guideStarClient;
    }

    @Override
    public String id() {
        return RULE_ID;
    }

    @Override
    public RuleResult evaluate(ValidationContext context) {
        if (guideStarClient.isListed(context.organization())) {
            return new RuleResult(RULE_ID, true, "");
        }
        return new RuleResult(RULE_ID, false, "Only approved organizations may receive grants");
    }
}
