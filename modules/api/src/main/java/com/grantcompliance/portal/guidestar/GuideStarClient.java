package com.grantcompliance.portal.guidestar;

/**
 * Lookup of whether an organization is an approved (listed) recipient. Only a mock implementation
 * exists; real GuideStar integration is out of scope.
 *
 * <p>behavior_id: BR-002 | source: BRD section 6 BR-002; artifacts/sprints/S1-plan.md
 * ASSUMPTION-S1-04 | confidence: explicit (rule), assumption (mock).
 */
public interface GuideStarClient {

    boolean isListed(String organizationName);
}
