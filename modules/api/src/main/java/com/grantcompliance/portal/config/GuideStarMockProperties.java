package com.grantcompliance.portal.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Seed list for the mocked GuideStar lookup.
 *
 * <p>behavior_id: BR-002 | source: artifacts/sprints/S1-plan.md ASSUMPTION-S1-04 (mock list,
 * default "Red Cross") | confidence: assumption.
 */
@ConfigurationProperties(prefix = "grantcompliance.guidestar.mock")
public class GuideStarMockProperties {

    private List<String> organizations = new ArrayList<>(List.of("Red Cross"));

    public List<String> getOrganizations() {
        return organizations;
    }

    public void setOrganizations(List<String> organizations) {
        this.organizations = organizations;
    }
}
