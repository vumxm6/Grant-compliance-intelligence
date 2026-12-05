package com.grantcompliance.portal.ai;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Deterministic, network-free stand-in for the AI provider (real provider: DQ-013 open).
 *
 * <p>behavior_id: FR-006 / FR-007 / FR-010 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md
 * section 6 AC-003, AC-004, AC-005; design contract ASSUMPTION-API-05 (risk HIGH iff any rule
 * failed; DQ-020 open) | confidence: assumption.
 */
@Component
@ConditionalOnProperty(prefix = "grantcompliance.ai", name = "provider", havingValue = "stub", matchIfMissing = true)
public class StubAiGateway implements AiGateway {

    private static final Pattern AMOUNT = Pattern.compile("\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)");
    // Greedy prefix picks the last " to " that is followed by " for ", so "I want to donate $X to Org for Purpose"
    // yields Org / Purpose rather than "donate $X to Org".
    private static final Pattern ORG_PURPOSE = Pattern.compile(
            "^.*\\bto\\s+(.+?)\\s+for\\s+(.+?)\\s*[.!?]?\\s*$", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    @Override
    public RiskLevel assessRisk(RiskAssessmentInput input) {
        List<String> failed = input.failedRuleIds();
        return failed != null && !failed.isEmpty() ? RiskLevel.HIGH : RiskLevel.LOW;
    }

    @Override
    public String explainRejection(List<FailedRuleInfo> failedRules) {
        String joined = failedRules.stream()
                .map(info -> info.ruleId() + " (" + info.detail() + ")")
                .collect(Collectors.joining("; "));
        return "This grant was rejected because it failed: " + joined;
    }

    @Override
    public ExtractedGrantFields extractGrantFields(String text) {
        if (text == null) {
            return new ExtractedGrantFields(null, null, null);
        }
        BigDecimal amount = null;
        Matcher amountMatcher = AMOUNT.matcher(text);
        if (amountMatcher.find()) {
            amount = new BigDecimal(amountMatcher.group(1).replace(",", ""));
        }
        String organization = null;
        String purpose = null;
        Matcher partsMatcher = ORG_PURPOSE.matcher(text);
        if (partsMatcher.matches()) {
            organization = partsMatcher.group(1).trim();
            purpose = partsMatcher.group(2).trim();
        }
        return new ExtractedGrantFields(amount, organization, purpose);
    }
}
