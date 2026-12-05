package com.grantcompliance.portal.service;

import com.grantcompliance.portal.ai.FailedRuleInfo;
import com.grantcompliance.portal.validation.RuleResult;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Encodes failed rule results into the denormalized audit columns and decodes them back.
 *
 * <p>behavior_id: BR-009 / FR-005 / AC-008 (failed rules persisted with ids and details) | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6; design contract
 * ASSUMPTION-API-03 | confidence: derived. Ids are comma-joined, details are joined by "; ".
 */
public final class FailedRuleCodec {

    private static final String ID_SEPARATOR = ",";
    private static final String DETAIL_SEPARATOR = "; ";

    private FailedRuleCodec() {
    }

    public static String encodeIds(List<RuleResult> failed) {
        return failed.stream().map(RuleResult::ruleId).collect(Collectors.joining(ID_SEPARATOR));
    }

    public static String encodeDetails(List<RuleResult> failed) {
        return failed.stream().map(RuleResult::detail).collect(Collectors.joining(DETAIL_SEPARATOR));
    }

    public static List<FailedRuleInfo> decode(String ids, String details) {
        List<FailedRuleInfo> result = new ArrayList<>();
        if (ids == null || ids.isBlank()) {
            return result;
        }
        String[] idParts = ids.split(ID_SEPARATOR);
        String[] detailParts = (details == null || details.isBlank())
                ? new String[0]
                : details.split(Pattern.quote(DETAIL_SEPARATOR));
        for (int i = 0; i < idParts.length; i++) {
            String detail = i < detailParts.length ? detailParts[i] : "";
            result.add(new FailedRuleInfo(idParts[i].trim(), detail));
        }
        return result;
    }
}
