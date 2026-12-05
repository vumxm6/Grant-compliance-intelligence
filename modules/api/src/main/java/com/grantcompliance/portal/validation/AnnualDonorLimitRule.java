package com.grantcompliance.portal.validation;

import com.grantcompliance.portal.config.RulesProperties;
import com.grantcompliance.portal.repository.GrantSubmissionQueryRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * BR-004: a donor's approved grants in a calendar year may not exceed the configured annual limit
 * (default 500000). Only previously APPROVED submissions of the same donor in the calendar year of
 * the submission date count; the total may equal the limit.
 *
 * <p>behavior_id: BR-004 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6
 * BR-004, NFR-002, AC-010; ASSUMPTION-001 / design contract ASSUMPTION-API-09 | confidence: explicit
 * (limit), assumption (calendar year, approved-only).
 */
@Component
public class AnnualDonorLimitRule implements ValidationRule {

    public static final String RULE_ID = "BR-004";

    private final GrantSubmissionQueryRepository repository;
    private final RulesProperties properties;

    public AnnualDonorLimitRule(GrantSubmissionQueryRepository repository, RulesProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    public String id() {
        return RULE_ID;
    }

    @Override
    public RuleResult evaluate(ValidationContext context) {
        BigDecimal limit = properties.getAnnualDonorLimit();
        LocalDate from = LocalDate.of(context.submittedOn().getYear(), 1, 1);
        LocalDate to = from.plusYears(1);
        BigDecimal prior = repository.sumAmountByDonorAndOutcomeBetween(
                context.donor(), Outcome.APPROVED.label(), from, to);
        if (prior == null) {
            prior = BigDecimal.ZERO;
        }
        BigDecimal requested = context.amount() == null ? BigDecimal.ZERO : context.amount();
        if (prior.add(requested).compareTo(limit) <= 0) {
            return new RuleResult(RULE_ID, true, "");
        }
        return new RuleResult(
                RULE_ID, false, "Annual donor limit of " + limit.toPlainString() + " would be exceeded");
    }
}
