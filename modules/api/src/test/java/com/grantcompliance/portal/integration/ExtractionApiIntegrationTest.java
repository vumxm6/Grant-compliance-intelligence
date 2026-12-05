package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/**
 * Natural-language extraction over HTTP with the stub AI (deterministic). Cases TC-API-071, 072, 073, 075, 077, 078.
 * Layer IT (H2 + Flyway, MockMvc).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class ExtractionApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String EXTRACTIONS = "/api/v1/grant-extractions";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static String textBody(String text) {
        return "{\"text\":\"" + text + "\"}";
    }

    private String extract(String token, String text) throws Exception {
        return postJson(EXTRACTIONS, token, textBody(text))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    /** Builds a submission body from exactly the three extracted values (amount, organization, purpose). */
    private static String submissionFrom(String extractionJson) throws Exception {
        JsonNode extracted = MAPPER.readTree(extractionJson);
        ObjectNode body = MAPPER.createObjectNode();
        body.set("amount", extracted.get("amount"));
        body.set("organization", extracted.get("organization"));
        body.set("purpose", extracted.get("purpose"));
        return MAPPER.writeValueAsString(body);
    }

    private Map<String, Object> submit(String token, String body) throws Exception {
        String json = postSubmission(token, body).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Map<String, Object> parsed = JsonPath.read(json, "$");
        return new LinkedHashMap<>(parsed);
    }

    // TC-API-071 | BR-007, BR-001, AC-006 | BRD BR-007; OAS extractGrantFields, createGrantSubmission
    @Test
    @DisplayName("TC-API-071 extracted over-limit values => Rejected BR-001, identical to the manual submission")
    void tcApi071ExtractedOverLimitSameAsManual() throws Exception {
        String token = login();

        String extraction = postJson(EXTRACTIONS, token,
                        textBody("I want to donate $30,000 to Red Cross for disaster relief."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(30000))
                .andExpect(jsonPath("$.organization").value("Red Cross"))
                .andExpect(jsonPath("$.purpose").value("disaster relief"))
                .andReturn().getResponse().getContentAsString();

        Map<String, Object> fromExtraction = submit(token, submissionFrom(extraction));
        Map<String, Object> manual = submit(token, submissionBody("30000", "Red Cross", "disaster relief"));

        assertThat(fromExtraction.get("outcome")).isEqualTo("Rejected");
        assertThat(fromExtraction.get("failedRules")).isEqualTo("BR-001");
        fromExtraction.remove("id");
        manual.remove("id");
        // outcome, failedRules, failedRuleDetails, rulesApplied and riskLevel all match; amount compared as a number.
        assertThat(fromExtraction.get("amount")).hasToString(String.valueOf(manual.get("amount")));
        for (String key : List.of("outcome", "failedRules", "failedRuleDetails", "rulesApplied", "riskLevel")) {
            assertThat(fromExtraction.get(key)).as(key).isEqualTo(manual.get(key));
        }
    }

    // TC-API-072 | BR-007, BR-002, BR-003, AC-006 | BRD BR-007 | ASSUMPTION-S1-04, ASSUMPTION-S1-05
    @Test
    @DisplayName("TC-API-072 extracted unapproved organization and politics purpose => Rejected BR-002,BR-003, High")
    void tcApi072ExtractedUnapprovedOrganizationAndPolitics() throws Exception {
        String token = login();

        String extraction = postJson(EXTRACTIONS, token,
                        textBody("I want to donate $15,000 to Unknown Charity for politics rally."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organization").value("Unknown Charity"))
                .andExpect(jsonPath("$.purpose").value("politics rally"))
                .andReturn().getResponse().getContentAsString();

        postSubmission(token, submissionFrom(extraction))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-002,BR-003"))
                .andExpect(jsonPath("$.riskLevel").value("High"));
    }

    // TC-API-073 | BR-008, FR-010, AC-006 | OAS ExtractionResponse
    @Test
    @DisplayName("TC-API-073 extraction response carries exactly amount, organization, purpose")
    void tcApi073ExtractionResponseHasOnlyThreeFields() throws Exception {
        String token = login();

        String json = extract(token, "I want to donate $15,000 to Red Cross for disaster relief.");

        Map<String, Object> body = JsonPath.read(json, "$");
        assertThat(body.keySet()).containsExactlyInAnyOrder("amount", "organization", "purpose");
    }

    // TC-API-075 | FR-010, AC-005 | OAS ExtractionRequest minLength 1, extractGrantFields 400 | ASSUMPTION-API-08
    @Test
    @DisplayName("TC-API-075 blank, whitespace or missing text => 400 VALIDATION_ERROR 'Invalid fields: text', nothing saved")
    void tcApi075BlankTextRejected() throws Exception {
        String token = login();
        long before = repository.count();
        List<String> bodies = new ArrayList<>(List.of("{\"text\":\"\"}", "{\"text\":\"   \"}", "{}"));

        for (String body : bodies) {
            postJson(EXTRACTIONS, token, body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.message").value("Invalid fields: text"));
        }
        assertThat(repository.count()).isEqualTo(before);
    }

    // TC-API-077 | FR-010, AC-005 | OAS ExtractionResponse (nullable parts) | DQ-010 open
    @Test
    @DisplayName("TC-API-077 sentence with amount only => 200, organization and purpose null")
    void tcApi077AmountOnly() throws Exception {
        String token = login();

        postJson(EXTRACTIONS, token, textBody("I want to donate $15,000."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(15000))
                .andExpect(jsonPath("$.organization").value(nullValue()))
                .andExpect(jsonPath("$.purpose").value(nullValue()));
    }

    // TC-API-078 | FR-010, AC-005 | OAS ExtractionResponse (nullable parts) | DQ-010 open
    @Test
    @DisplayName("TC-API-078 sentence with no extractable part => 200, all three null, nothing saved")
    void tcApi078NothingExtractable() throws Exception {
        String token = login();
        long before = repository.count();

        postJson(EXTRACTIONS, token, textBody("hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(nullValue()))
                .andExpect(jsonPath("$.organization").value(nullValue()))
                .andExpect(jsonPath("$.purpose").value(nullValue()));

        assertThat(repository.count()).isEqualTo(before);
    }
}
