package com.grantcompliance.portal.support;

import com.grantcompliance.portal.config.GuideStarMockProperties;
import com.grantcompliance.portal.config.RulesProperties;
import com.grantcompliance.portal.dto.GrantSubmissionRequest;
import com.grantcompliance.portal.guidestar.MockGuideStarClient;
import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import com.grantcompliance.portal.validation.AmountLimitRule;
import com.grantcompliance.portal.validation.AnnualDonorLimitRule;
import com.grantcompliance.portal.validation.ApprovedOrganizationRule;
import com.grantcompliance.portal.validation.PoliticsKeywordRule;
import com.grantcompliance.portal.validation.ValidationContext;
import com.grantcompliance.portal.validation.ValidationEngine;
import com.grantcompliance.portal.validation.ValidationRule;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Shared builders for the test sources. Fixture values only; no credentials. */
public final class Fixtures {

    public static final String DONOR = "test-admin";
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 4);
    public static final String RED_CROSS = "Red Cross";
    public static final String RELIEF = "disaster relief";

    private Fixtures() {
    }

    public static ValidationContext context(String amount, String organization, String purpose) {
        return new ValidationContext(new BigDecimal(amount), organization, purpose, DONOR, TODAY);
    }

    public static GrantSubmissionRequest request(String amount, String organization, String purpose) {
        GrantSubmissionRequest request = new GrantSubmissionRequest();
        request.setAmount(amount == null ? null : new BigDecimal(amount));
        request.setOrganization(organization);
        request.setPurpose(purpose);
        return request;
    }

    public static RulesProperties rulesProperties() {
        return new RulesProperties();
    }

    public static MockGuideStarClient guideStar() {
        return new MockGuideStarClient(new GuideStarMockProperties());
    }

    /** The four real rules in a deliberately shuffled order, wired to the supplied query repository. */
    public static List<ValidationRule> rules(GrantSubmissionQueryRepository queryRepository, RulesProperties properties) {
        return List.of(
                new AnnualDonorLimitRule(queryRepository, properties),
                new PoliticsKeywordRule(properties),
                new ApprovedOrganizationRule(guideStar()),
                new AmountLimitRule());
    }

    public static ValidationEngine engine(GrantSubmissionQueryRepository queryRepository) {
        return new ValidationEngine(rules(queryRepository, rulesProperties()));
    }
}
