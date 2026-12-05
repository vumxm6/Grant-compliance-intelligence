package com.grantcompliance.portal.service;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.RiskAssessmentInput;
import com.grantcompliance.portal.ai.RiskLevel;
import com.grantcompliance.portal.config.RulesProperties;
import com.grantcompliance.portal.validation.Outcome;
import com.grantcompliance.portal.validation.RuleResult;
import com.grantcompliance.portal.validation.ValidationContext;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Advisory risk level, computed after (and never influencing) validation.
 *
 * <p>behavior_id: FR-006 / BR-010 / BR-006 / AC-012 / AC-014 | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6; design contract
 * ASSUMPTION-API-02, ASSUMPTION-API-06 (DQ-API-02, DQ-020a/b open) | confidence: explicit for
 * Approved=>Low, assumption for the keyword/AI combination.
 */
@Service
public class RiskAssessmentService {

    private static final Logger LOG = LoggerFactory.getLogger(RiskAssessmentService.class);

    private final AiGateway gateway;
    private final RulesProperties rulesProperties;

    public RiskAssessmentService(AiGateway gateway, RulesProperties rulesProperties) {
        this.gateway = gateway;
        this.rulesProperties = rulesProperties;
    }

    /** Returns empty only when the AI is unavailable for a Rejected grant. */
    public Optional<RiskLevel> assess(Outcome outcome, ValidationContext context, List<RuleResult> failed) {
        if (outcome == Outcome.APPROVED) {
            return Optional.of(RiskLevel.LOW);
        }
        if (containsPoliticalKeyword(context.purpose())) {
            return Optional.of(RiskLevel.HIGH);
        }
        try {
            List<String> failedIds = failed.stream().map(RuleResult::ruleId).toList();
            RiskLevel level = gateway.assessRisk(new RiskAssessmentInput(
                    context.amount(), context.organization(), context.purpose(), failedIds));
            return Optional.ofNullable(level);
        } catch (RuntimeException ex) {
            // Advisory only: outcome is untouched, risk is absent (ASSUMPTION-API-02). No payload logged.
            LOG.warn("AI risk assessment unavailable: {}", ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private boolean containsPoliticalKeyword(String purpose) {
        if (purpose == null) {
            return false;
        }
        String lowered = purpose.toLowerCase(Locale.ROOT);
        for (String keyword : rulesProperties.getPoliticalKeywords()) {
            if (keyword != null && !keyword.isBlank() && lowered.contains(keyword.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
