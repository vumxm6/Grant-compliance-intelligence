package com.grantcompliance.portal.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurable rule parameters.
 *
 * <p>behavior_id: BR-004 / NFR-002 (annual donor limit configurable, default 500000) and BR-003
 * keyword list | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6 BR-003,
 * BR-004, NFR-002; artifacts/sprints/S1-plan.md ASSUMPTION-S1-05 | confidence: explicit (limit),
 * assumption (keyword list "Politics").
 */
@ConfigurationProperties(prefix = "grantcompliance.rules")
public class RulesProperties {

    private BigDecimal annualDonorLimit = new BigDecimal("500000");
    private List<String> politicalKeywords = new ArrayList<>(List.of("Politics"));

    public BigDecimal getAnnualDonorLimit() {
        return annualDonorLimit;
    }

    public void setAnnualDonorLimit(BigDecimal annualDonorLimit) {
        this.annualDonorLimit = annualDonorLimit;
    }

    public List<String> getPoliticalKeywords() {
        return politicalKeywords;
    }

    public void setPoliticalKeywords(List<String> politicalKeywords) {
        this.politicalKeywords = politicalKeywords;
    }
}
