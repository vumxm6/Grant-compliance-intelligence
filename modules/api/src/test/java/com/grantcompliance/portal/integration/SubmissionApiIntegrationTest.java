package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Submission endpoint over HTTP with real H2 + Flyway. Cases TC-API-011, 012, 013 (BR-004 repository query),
 * TC-API-032, 036, 037, 049, 051, 052. Layer IT.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class SubmissionApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String RED_CROSS_RELIEF_20000 = submissionBody("20000", "Red Cross", "disaster relief");

    @Test
    @DisplayName("TC-API-011 prior Rejected grant is not counted toward the annual limit")
    void tcApi011RejectedGrantNotCounted() throws Exception {
        insertRow("seed-rejected", "test-admin", "490000", "Rejected", LocalDate.of(2026, 3, 1));
        String token = login();

        postSubmission(token, RED_CROSS_RELIEF_20000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"))
                .andExpect(jsonPath("$.failedRules").value(""));
    }

    @Test
    @DisplayName("TC-API-012 previous-year approved grant is not counted (calendar-year boundary)")
    void tcApi012PreviousYearNotCounted() throws Exception {
        insertRow("seed-2025", "test-admin", "490000", "Approved", LocalDate.of(2025, 12, 31));
        clock.set(Instant.parse("2026-01-01T00:00:00Z"));
        String token = login();

        postSubmission(token, RED_CROSS_RELIEF_20000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"))
                .andExpect(jsonPath("$.submittedOn").value("2026-01-01"));
    }

    @Test
    @DisplayName("TC-API-013 another donor's approved grants are not counted")
    void tcApi013OtherDonorNotCounted() throws Exception {
        insertRow("seed-other", "other-donor", "490000", "Approved", LocalDate.of(2026, 6, 1));
        String token = login();

        postSubmission(token, RED_CROSS_RELIEF_20000)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"));
    }

    @Test
    @DisplayName("TC-API-032 extracted values submitted give the same outcome as the manual form")
    void tcApi032ExtractedValuesMatchManualForm() throws Exception {
        String token = login();
        String extractionJson = postJson("/api/v1/grant-extractions", token,
                "{\"text\":\"I want to donate $15,000 to Red Cross for disaster relief.\"}")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Object amount = com.jayway.jsonpath.JsonPath.read(extractionJson, "$.amount");
        String organization = com.jayway.jsonpath.JsonPath.read(extractionJson, "$.organization");
        String purpose = com.jayway.jsonpath.JsonPath.read(extractionJson, "$.purpose");

        ResultActions extracted = postSubmission(token, submissionBody(String.valueOf(amount), organization, purpose));
        ResultActions manual = postSubmission(token, submissionBody("15000", "Red Cross", "disaster relief"));

        extracted.andExpect(status().isCreated());
        manual.andExpect(status().isCreated());
        for (ResultActions actions : new ResultActions[] {extracted, manual}) {
            actions.andExpect(jsonPath("$.outcome").value("Approved"))
                    .andExpect(jsonPath("$.rulesApplied").value("BR-001,BR-002,BR-003,BR-004"))
                    .andExpect(jsonPath("$.riskLevel").value("Low"));
        }
    }

    @Test
    @DisplayName("TC-API-036 missing organization => 400 VALIDATION_ERROR, nothing saved")
    void tcApi036MissingOrganization() throws Exception {
        String token = login();

        postSubmission(token, "{\"amount\":15000,\"purpose\":\"disaster relief\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("organization")));

        assertThat(repository.count()).isZero();
    }

    @Test
    @DisplayName("TC-API-037 missing amount => 400 VALIDATION_ERROR, nothing saved")
    void tcApi037MissingAmount() throws Exception {
        String token = login();

        postSubmission(token, "{\"organization\":\"Red Cross\",\"purpose\":\"disaster relief\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("amount is required"));

        assertThat(repository.count()).isZero();
    }

    @Test
    @DisplayName("TC-API-049 malformed JSON body => 400 VALIDATION_ERROR")
    void tcApi049MalformedJson() throws Exception {
        String token = login();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/v1/grant-submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"amount\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));

        assertThat(repository.count()).isZero();
    }

    @Test
    @DisplayName("TC-API-051 missing or blank purpose => 400 VALIDATION_ERROR, nothing saved")
    void tcApi051MissingOrBlankPurpose() throws Exception {
        String token = login();

        postSubmission(token, "{\"amount\":15000,\"organization\":\"Red Cross\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Invalid fields: purpose"));
        postSubmission(token, "{\"amount\":15000,\"organization\":\"Red Cross\",\"purpose\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Invalid fields: purpose"));

        assertThat(repository.count()).isZero();
    }

    @Test
    @DisplayName("TC-API-052 blank-string organization => 400 VALIDATION_ERROR, nothing saved")
    void tcApi052BlankOrganization() throws Exception {
        String token = login();

        postSubmission(token, "{\"amount\":15000,\"organization\":\"\",\"purpose\":\"disaster relief\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Invalid fields: organization"));
        postSubmission(token, "{\"amount\":15000,\"organization\":\"   \",\"purpose\":\"disaster relief\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Invalid fields: organization"));

        assertThat(repository.count()).isZero();
    }
}
