package com.grantcompliance.portal.guidestar;

import com.grantcompliance.portal.config.GuideStarMockProperties;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Mock GuideStar: exact match on the organization name as submitted; null is not listed.
 *
 * <p>behavior_id: BR-002 | source: ASSUMPTION-S1-04, design contract ASSUMPTION-API-10 (DQ-API-08)
 * | confidence: assumption.
 */
@Component
public class MockGuideStarClient implements GuideStarClient {

    private final Set<String> listed;

    public MockGuideStarClient(GuideStarMockProperties properties) {
        this.listed = new HashSet<>(properties.getOrganizations());
    }

    @Override
    public boolean isListed(String organizationName) {
        if (organizationName == null) {
            return false;
        }
        return listed.contains(organizationName);
    }
}
