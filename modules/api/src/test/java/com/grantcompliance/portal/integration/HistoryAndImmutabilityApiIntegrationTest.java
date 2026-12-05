package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

/**
 * Audit history and immutability over HTTP. Cases TC-API-076 and TC-API-079 (FR-008, FR-009, BR-009, AC-008).
 * Layer IT (H2 + Flyway, MockMvc).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class HistoryAndImmutabilityApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // TC-API-076 | FR-008, FR-009, BR-009, AC-008 | BRD AC-008 ("however entered"), BR-009
    @Test
    @DisplayName("TC-API-076 NL-entered submission appears in history with outcome and rulesApplied")
    void tcApi076NaturalLanguageSubmissionInHistory() throws Exception {
        String token = login();
        String extraction = postJson("/api/v1/grant-extractions", token,
                "{\"text\":\"I want to donate $15,000 to Red Cross for disaster relief.\"}")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode extracted = MAPPER.readTree(extraction);
        ObjectNode body = MAPPER.createObjectNode();
        body.set("amount", extracted.get("amount"));
        body.set("organization", extracted.get("organization"));
        body.set("purpose", extracted.get("purpose"));
        postSubmission(token, MAPPER.writeValueAsString(body)).andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].amount").value(15000))
                .andExpect(jsonPath("$[0].organization").value("Red Cross"))
                .andExpect(jsonPath("$[0].purpose").value("disaster relief"))
                .andExpect(jsonPath("$[0].outcome").value("Approved"))
                .andExpect(jsonPath("$[0].riskLevel").value("Low"))
                .andExpect(jsonPath("$[0].rulesApplied").value("BR-001,BR-002,BR-003,BR-004"))
                .andExpect(jsonPath("$[0].failedRules").value(""));
    }

    // TC-API-079 | BR-009, FR-008, AC-008 | BRD BR-009; OAS paths (GET, POST only), "Immutable once stored"
    @Test
    @DisplayName("TC-API-079 stored submission cannot be changed or deleted: PUT and DELETE are not 2xx, entry unchanged")
    void tcApi079StoredSubmissionImmutable() throws Exception {
        String token = login();
        String id = readString(
                postSubmission(token, submissionBody("30000", "Red Cross", "disaster relief"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Rejected")),
                "$.id");
        String uri = "/api/v1/grant-submissions/" + id;

        int putStatus = mockMvc.perform(put(uri).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"outcome\":\"Approved\"}"))
                .andReturn().getResponse().getStatus();
        int deleteStatus = mockMvc.perform(delete(uri).header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getStatus();

        assertThat(putStatus / 100).as("PUT status " + putStatus + " must not be 2xx").isNotEqualTo(2);
        assertThat(deleteStatus / 100).as("DELETE status " + deleteStatus + " must not be 2xx").isNotEqualTo(2);

        String entry = "$[?(@.id=='" + id + "')]";
        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath(entry + ".outcome").value("Rejected"))
                .andExpect(jsonPath(entry + ".failedRules").value("BR-001"));
        // JSON path filters yield doubles (30000.0), so the amount is compared numerically on the stored row.
        GrantSubmissionEntity stored = repository.findById(id).orElseThrow();
        assertThat(stored.getOutcome()).isEqualTo("Rejected");
        assertThat(stored.getAmount()).isEqualByComparingTo("30000");
        String listJson = mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        java.util.List<Number> amounts = com.jayway.jsonpath.JsonPath.read(listJson, entry + ".amount");
        assertThat(amounts).hasSize(1);
        assertThat(amounts.get(0).doubleValue()).isEqualTo(30000.0);
    }
}
