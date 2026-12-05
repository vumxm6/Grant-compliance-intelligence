package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.RiskLevel;
import com.grantcompliance.portal.ai.StubAiGateway;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.security.CurrentDonor;
import com.grantcompliance.portal.support.Fixtures;
import com.grantcompliance.portal.support.ScriptedAiGateway;
import com.grantcompliance.portal.support.SubmissionFixture;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** SubmissionOrchestrator (BR-006, FR-006, BR-010, FR-002 amount guard). Cases TC-API-019 and TC-API-024. Layer api. */
class SubmissionOrchestratorTest {

    private static GrantSubmissionEntity submit(AiGateway gateway, String amount) {
        try (SubmissionFixture fx = new SubmissionFixture(gateway, null)) {
            return fx.orchestrator.submit(Fixtures.request(amount, Fixtures.RED_CROSS, Fixtures.RELIEF));
        }
    }

    @Test
    @DisplayName("TC-API-019 AI throws or changes its answer => outcome unchanged")
    void tcApi019AiBehaviourNeverChangesOutcome() {
        GrantSubmissionEntity withLow = submit(ScriptedAiGateway.returning(RiskLevel.LOW), "30000");
        GrantSubmissionEntity withHigh = submit(ScriptedAiGateway.returning(RiskLevel.HIGH), "30000");
        GrantSubmissionEntity withFailure = submit(ScriptedAiGateway.unavailable(), "30000");

        for (GrantSubmissionEntity entity : List.of(withLow, withHigh, withFailure)) {
            assertThat(entity.getOutcome()).isEqualTo("Rejected");
            assertThat(entity.getFailedRules()).isEqualTo("BR-001");
        }
    }

    @Test
    @DisplayName("TC-API-024 risk label is only Low or High")
    void tcApi024RiskLabelsOnlyLowOrHigh() {
        assertThat(Arrays.stream(RiskLevel.values()).map(RiskLevel::label).toList())
                .containsExactlyInAnyOrder("Low", "High");

        GrantSubmissionEntity approved = submit(new StubAiGateway(), "15000");
        GrantSubmissionEntity rejected = submit(new StubAiGateway(), "30000");

        assertThat(approved.getRiskLevel()).isEqualTo("Low");
        assertThat(rejected.getRiskLevel()).isEqualTo("High");
    }

    @Test
    @DisplayName("FR-002 supporting: missing amount is a 400 VALIDATION_ERROR before any rule runs")
    void supportingMissingAmountRejectedBeforeRules() {
        try (SubmissionFixture fx = new SubmissionFixture(new StubAiGateway(), null)) {
            assertThatThrownBy(() -> fx.orchestrator.submit(Fixtures.request(null, Fixtures.RED_CROSS, Fixtures.RELIEF)))
                    .isInstanceOfSatisfying(ApiException.class, ex -> {
                        assertThat(ex.getStatus().value()).isEqualTo(400);
                        assertThat(ex.getCode()).isEqualTo("VALIDATION_ERROR");
                        assertThat(ex.getMessage()).isEqualTo("amount is required");
                    });
            assertThat(fx.store).isEmpty();
        }
    }

    @Test
    @DisplayName("FR-001 supporting: submit without an authenticated donor is a 401")
    void supportingNoDonorIsUnauthorized() {
        try (SubmissionFixture fx = new SubmissionFixture(new StubAiGateway(), null)) {
            CurrentDonor.clear();
            assertThatThrownBy(() -> fx.orchestrator.submit(Fixtures.request("15000", Fixtures.RED_CROSS, Fixtures.RELIEF)))
                    .isInstanceOfSatisfying(ApiException.class,
                            ex -> assertThat(ex.getStatus().value()).isEqualTo(401));
            assertThat(fx.store).isEmpty();
        }
    }
}
