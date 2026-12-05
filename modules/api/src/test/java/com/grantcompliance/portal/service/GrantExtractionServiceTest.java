package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grantcompliance.portal.ai.StubAiGateway;
import com.grantcompliance.portal.dto.ExtractionResponse;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.support.ScriptedAiGateway;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** GrantExtractionService (FR-010, BR-008). Case TC-API-047 (layer api). The service has no repository dependency. */
class GrantExtractionServiceTest {

    private static final String EXAMPLE = "I want to donate $15,000 to Red Cross for disaster relief.";

    @Test
    @DisplayName("TC-API-047 extraction with AI unavailable => 503 AI_UNAVAILABLE")
    void tcApi047AiUnavailableIs503() {
        GrantExtractionService service = new GrantExtractionService(ScriptedAiGateway.unavailable());

        assertThatThrownBy(() -> service.extract(EXAMPLE)).isInstanceOfSatisfying(ApiException.class, ex -> {
            assertThat(ex.getStatus().value()).isEqualTo(503);
            assertThat(ex.getCode()).isEqualTo("AI_UNAVAILABLE");
        });
    }

    @Test
    @DisplayName("FR-010 supporting: stub extraction maps the example sentence to the three fields")
    void supportingExampleSentenceExtracted() {
        ExtractionResponse response = new GrantExtractionService(new StubAiGateway()).extract(EXAMPLE);

        assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("15000"));
        assertThat(response.organization()).isEqualTo("Red Cross");
        assertThat(response.purpose()).isEqualTo("disaster relief");
    }

    @Test
    @DisplayName("FR-010 supporting: gateway returning null yields an all-null response, not an error")
    void supportingNullFieldsTolerated() {
        com.grantcompliance.portal.ai.AiGateway nullGateway = new StubAiGateway() {
            @Override
            public com.grantcompliance.portal.ai.ExtractedGrantFields extractGrantFields(String text) {
                return null;
            }
        };

        ExtractionResponse response = new GrantExtractionService(nullGateway).extract(EXAMPLE);

        assertThat(response.amount()).isNull();
        assertThat(response.organization()).isNull();
        assertThat(response.purpose()).isNull();
    }
}
