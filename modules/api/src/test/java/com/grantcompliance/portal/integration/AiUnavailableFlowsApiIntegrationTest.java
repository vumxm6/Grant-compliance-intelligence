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

/**
 * Behavior with an AI provider that fails on every call. Cases TC-API-064, TC-API-074, TC-API-080 (ASSUMPTION-API-02).
 * Layer IT (H2 + Flyway, MockMvc).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestSupportConfig.class, AiUnavailableFlowsApiIntegrationTest.DownAiConfig.class})
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-ai-down-flows;DB_CLOSE_DELAY=-1"})
class AiUnavailableFlowsApiIntegrationTest extends AbstractApiIntegrationTest {

    @TestConfiguration
    static class DownAiConfig {

        @Bean
        @Primary
        AiGateway alwaysUnavailableAiGateway() {
            return ScriptedAiGateway.unavailable();
        }
    }

    // TC-API-064 | BR-010, FR-006, AC-014 | BRD BR-010; OAS riskLevel description | ASSUMPTION-API-02
    @Test
    @DisplayName("TC-API-064 Approved grant with AI unavailable => 201 Approved, riskLevel Low (stored Low)")
    void tcApi064ApprovedWithAiUnavailableIsLow() throws Exception {
        String token = login();

        String id = readString(
                postSubmission(token, submissionBody("15000", "Red Cross", "disaster relief"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Approved"))
                        .andExpect(jsonPath("$.riskLevel").value("Low")),
                "$.id");

        GrantSubmissionEntity row = repository.findById(id).orElseThrow();
        assertThat(row.getRiskLevel()).isEqualTo("Low");
    }

    // TC-API-074 | BR-008, FR-010, AC-006 | BRD BR-008; OAS extractGrantFields 503 | ASSUMPTION-API-02
    @Test
    @DisplayName("TC-API-074 extraction with AI unavailable => 503 AI_UNAVAILABLE, nothing saved")
    void tcApi074ExtractionWithAiUnavailableSavesNothing() throws Exception {
        String token = login();
        long before = repository.count();

        postJson("/api/v1/grant-extractions", token,
                "{\"text\":\"I want to donate $15,000 to Red Cross for disaster relief.\"}")
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("AI service unavailable"));

        assertThat(repository.count()).isEqualTo(before);
    }

    // TC-API-080 | FR-007, BR-006, AC-004, AC-009 | BRD FR-007, BR-006; OAS explainRejection 503
    @Test
    @DisplayName("TC-API-080 explain with AI unavailable => 503 AI_UNAVAILABLE, submission still Rejected")
    void tcApi080ExplainWithAiUnavailableLeavesSubmissionRejected() throws Exception {
        String token = login();
        String id = readString(
                postSubmission(token, submissionBody("30000", "Red Cross", "disaster relief"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Rejected")),
                "$.id");

        postJson("/api/v1/grant-submissions/" + id + "/explanation", token, "")
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("AI service unavailable"));

        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='" + id + "')].outcome").value("Rejected"))
                .andExpect(jsonPath("$[?(@.id=='" + id + "')].failedRules").value("BR-001"));
    }
}
