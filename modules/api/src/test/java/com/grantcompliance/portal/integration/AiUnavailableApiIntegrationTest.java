package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.support.ScriptedAiGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

/** FR-006, FR-008, ASSUMPTION-API-02: AI unavailable on a Rejected grant. Case TC-API-050. Layer IT. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestSupportConfig.class, AiUnavailableApiIntegrationTest.UnavailableAiConfig.class})
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-ai-down;DB_CLOSE_DELAY=-1"})
class AiUnavailableApiIntegrationTest extends AbstractApiIntegrationTest {

    /** Replaces the stub gateway with one whose every call fails like a provider timeout. */
    @TestConfiguration
    static class UnavailableAiConfig {

        @Bean
        @Primary
        AiGateway unavailableAiGateway() {
            return ScriptedAiGateway.unavailable();
        }
    }

    @Test
    @DisplayName("TC-API-050 Rejected with AI unavailable persists riskLevel null, outcome still Rejected")
    void tcApi050RejectedWithAiUnavailablePersistsNullRisk() throws Exception {
        String token = login();

        String id = readString(
                postSubmission(token, submissionBody("30000", "Red Cross", "disaster relief"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Rejected"))
                        .andExpect(jsonPath("$.riskLevel").isEmpty()),
                "$.id");

        GrantSubmissionEntity row = repository.findById(id).orElseThrow();
        assertThat(row.getOutcome()).isEqualTo("Rejected");
        assertThat(row.getRiskLevel()).isNull();

        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].riskLevel").isEmpty());
    }
}
