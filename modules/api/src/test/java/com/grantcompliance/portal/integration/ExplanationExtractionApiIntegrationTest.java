package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/** Rejection explanation and grant extraction over HTTP. Cases TC-API-025, 026, 027, 029, 030, 031. Layer IT. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class ExplanationExtractionApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String EXAMPLE_SENTENCE =
            "{\"text\":\"I want to donate $15,000 to Red Cross for disaster relief.\"}";

    @Test
    @DisplayName("TC-API-025 explanation references each failed rule id")
    void tcApi025ExplanationReferencesFailedRules() throws Exception {
        String token = login();
        String id = readString(
                postSubmission(token, submissionBody("30000", "Unknown Charity", "disaster relief"))
                        .andExpect(status().isCreated()),
                "$.id");

        postJson("/api/v1/grant-submissions/" + id + "/explanation", token, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.submissionId").value(id))
                .andExpect(jsonPath("$.explanation").value(org.hamcrest.Matchers.containsString("BR-001")))
                .andExpect(jsonPath("$.explanation").value(org.hamcrest.Matchers.containsString("BR-002")));
    }

    @Test
    @DisplayName("TC-API-026 explain an Approved submission => 409 NOT_REJECTED")
    void tcApi026ApprovedCannotBeExplained() throws Exception {
        String token = login();
        String id = readString(
                postSubmission(token, submissionBody("15000", "Red Cross", "disaster relief"))
                        .andExpect(status().isCreated()),
                "$.id");

        postJson("/api/v1/grant-submissions/" + id + "/explanation", token, "")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_REJECTED"))
                .andExpect(jsonPath("$.message").value("Only rejected submissions can be explained"));
    }

    @Test
    @DisplayName("TC-API-027 explain an unknown id => 404 NOT_FOUND")
    void tcApi027UnknownIdNotFound() throws Exception {
        String token = login();

        postJson("/api/v1/grant-submissions/does-not-exist/explanation", token, "")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Submission not found"));
    }

    @Test
    @DisplayName("TC-API-029 extraction of the example sentence => 15000 / Red Cross / disaster relief")
    void tcApi029ExtractionOfExampleSentence() throws Exception {
        String token = login();

        postJson("/api/v1/grant-extractions", token, EXAMPLE_SENTENCE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(15000))
                .andExpect(jsonPath("$.organization").value("Red Cross"))
                .andExpect(jsonPath("$.purpose").value("disaster relief"));
    }

    @Test
    @DisplayName("TC-API-030 extraction never saves a submission")
    void tcApi030ExtractionSavesNothing() throws Exception {
        String token = login();
        long before = repository.count();

        postJson("/api/v1/grant-extractions", token, EXAMPLE_SENTENCE).andExpect(status().isOk());

        assertThat(repository.count()).isEqualTo(before);
        String listJson = mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Object> entries = JsonPath.read(listJson, "$");
        assertThat(entries).hasSize((int) before);
    }

    @Test
    @DisplayName("TC-API-031 sentence without an amount => 200 with null amount")
    void tcApi031SentenceWithoutAmount() throws Exception {
        String token = login();

        postJson("/api/v1/grant-extractions", token,
                "{\"text\":\"I want to donate to Red Cross for disaster relief.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").isEmpty())
                .andExpect(jsonPath("$.organization").value("Red Cross"))
                .andExpect(jsonPath("$.purpose").value("disaster relief"));
    }
}
