package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.ai.FailedRuleInfo;
import com.grantcompliance.portal.validation.RuleResult;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** FailedRuleCodec supporting tests (FR-005, FR-007, BR-009: ids and details stored on the audit row). */
class FailedRuleCodecTest {

    private static final List<RuleResult> FAILED = List.of(
            new RuleResult("BR-001", false, "Grant amount must be less than or equal to 25000"),
            new RuleResult("BR-003", false, "Grants may not fund political activities"));

    @Test
    @DisplayName("FR-005 supporting: ids joined by comma, details joined by semicolon")
    void encodesIdsAndDetails() {
        assertThat(FailedRuleCodec.encodeIds(FAILED)).isEqualTo("BR-001,BR-003");
        assertThat(FailedRuleCodec.encodeDetails(FAILED))
                .isEqualTo("Grant amount must be less than or equal to 25000; Grants may not fund political activities");
    }

    @Test
    @DisplayName("FR-007 supporting: encode then decode round-trips ids and details")
    void roundTrips() {
        List<FailedRuleInfo> decoded =
                FailedRuleCodec.decode(FailedRuleCodec.encodeIds(FAILED), FailedRuleCodec.encodeDetails(FAILED));

        assertThat(decoded).containsExactly(
                new FailedRuleInfo("BR-001", "Grant amount must be less than or equal to 25000"),
                new FailedRuleInfo("BR-003", "Grants may not fund political activities"));
    }

    @Test
    @DisplayName("FR-007 supporting: blank ids decode to an empty list; missing details decode to empty text")
    void decodesBlankAndMissing() {
        assertThat(FailedRuleCodec.decode("", "")).isEmpty();
        assertThat(FailedRuleCodec.decode(null, null)).isEmpty();
        assertThat(FailedRuleCodec.decode("BR-002", null)).containsExactly(new FailedRuleInfo("BR-002", ""));
        assertThat(FailedRuleCodec.encodeIds(List.of())).isEmpty();
    }
}
