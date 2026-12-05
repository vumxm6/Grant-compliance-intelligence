package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grantcompliance.portal.ai.StubAiGateway;
import com.grantcompliance.portal.dto.ExplanationResponse;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import com.grantcompliance.portal.support.ScriptedAiGateway;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** RejectionExplanationService (FR-007). Case TC-API-028 (layer api); other FR-007 cases run as HTTP integration tests. */
class RejectionExplanationServiceTest {

    private final GrantSubmissionRepository repository = mock(GrantSubmissionRepository.class);

    private GrantSubmissionEntity entity(String outcome) {
        GrantSubmissionEntity entity = new GrantSubmissionEntity();
        entity.setId("s-1");
        entity.setOutcome(outcome);
        entity.setFailedRules("BR-001");
        entity.setFailedRuleDetails("Grant amount must be less than or equal to 25000");
        return entity;
    }

    @Test
    @DisplayName("TC-API-028 explain with AI unavailable => 503 AI_UNAVAILABLE")
    void tcApi028AiUnavailableIs503() {
        when(repository.findById("s-1")).thenReturn(Optional.of(entity("Rejected")));
        RejectionExplanationService service =
                new RejectionExplanationService(repository, ScriptedAiGateway.unavailable());

        assertThatThrownBy(() -> service.explain("s-1")).isInstanceOfSatisfying(ApiException.class, ex -> {
            assertThat(ex.getStatus().value()).isEqualTo(503);
            assertThat(ex.getCode()).isEqualTo("AI_UNAVAILABLE");
            assertThat(ex.getMessage()).isEqualTo("AI service unavailable");
        });
    }

    @Test
    @DisplayName("FR-007 supporting: Rejected submission is explained with the failed rule id and detail")
    void supportingRejectedSubmissionExplained() {
        when(repository.findById("s-1")).thenReturn(Optional.of(entity("Rejected")));
        RejectionExplanationService service = new RejectionExplanationService(repository, new StubAiGateway());

        ExplanationResponse response = service.explain("s-1");

        assertThat(response.submissionId()).isEqualTo("s-1");
        assertThat(response.explanation()).contains("BR-001").contains("Grant amount must be less than or equal to 25000");
    }

    @Test
    @DisplayName("FR-007 supporting: Approved submission => 409 NOT_REJECTED, unknown id => 404 NOT_FOUND")
    void supportingApprovedAndUnknownAreRefused() {
        when(repository.findById("s-1")).thenReturn(Optional.of(entity("Approved")));
        when(repository.findById("missing")).thenReturn(Optional.empty());
        RejectionExplanationService service = new RejectionExplanationService(repository, new StubAiGateway());

        assertThatThrownBy(() -> service.explain("s-1")).isInstanceOfSatisfying(ApiException.class, ex -> {
            assertThat(ex.getStatus().value()).isEqualTo(409);
            assertThat(ex.getCode()).isEqualTo("NOT_REJECTED");
        });
        assertThatThrownBy(() -> service.explain("missing")).isInstanceOfSatisfying(ApiException.class, ex -> {
            assertThat(ex.getStatus().value()).isEqualTo(404);
            assertThat(ex.getCode()).isEqualTo("NOT_FOUND");
        });
    }
}
