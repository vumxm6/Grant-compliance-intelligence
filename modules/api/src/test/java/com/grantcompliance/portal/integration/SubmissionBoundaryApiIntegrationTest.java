package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/**
 * Submission rule, boundary and determinism cases over HTTP (stub AI, GuideStar mock [Red Cross], limit 500000).
 * Cases TC-API-054, 055, 056, 058, 059, 060, 061, 062, 063, 065, 070. Layer IT (H2 + Flyway, MockMvc).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class SubmissionBoundaryApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String ANNUAL_DETAIL = "Annual donor limit of 500000 would be exceeded";
    private static final String AMOUNT_DETAIL = "Grant amount must be less than or equal to 25000";
    private static final String ORG_DETAIL = "Only approved organizations may receive grants";
    private static final String POLITICS_DETAIL = "Grants may not fund political activities";

    // TC-API-054 | FR-002, AC-002 | OAS GrantSubmissionRequest.amount number, createGrantSubmission 400
    @Test
    @DisplayName("TC-API-054 non-numeric amount => 400 Malformed request body, nothing stored")
    void tcApi054NonNumericAmount() throws Exception {
        String token = login();
        long before = repository.count();

        postSubmission(token, "{\"amount\":\"abc\",\"organization\":\"Red Cross\",\"purpose\":\"disaster relief\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));

        assertThat(repository.count()).isEqualTo(before);
    }

    // TC-API-055 | FR-003, FR-005, FR-008, BR-009, AC-003, AC-008 | BRD FR-003, FR-005, BR-009
    @Test
    @DisplayName("TC-API-055 all four rules fail => Rejected, four failedRules in order, details joined by '; '")
    void tcApi055AllFourRulesFail() throws Exception {
        insertRow("seed-1", "test-admin", "480000", "Approved", LocalDate.of(2026, 3, 1));
        String token = login();
        String expectedDetails = String.join("; ", AMOUNT_DETAIL, ORG_DETAIL, POLITICS_DETAIL, ANNUAL_DETAIL);

        String id = readString(
                postSubmission(token, submissionBody("30000", "Unknown Charity", "Politics rally"))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Rejected"))
                        .andExpect(jsonPath("$.rulesApplied").value("BR-001,BR-002,BR-003,BR-004"))
                        .andExpect(jsonPath("$.failedRules").value("BR-001,BR-002,BR-003,BR-004"))
                        .andExpect(jsonPath("$.failedRuleDetails").value(expectedDetails)),
                "$.id");

        GrantSubmissionEntity row = repository.findById(id).orElseThrow();
        assertThat(row.getRulesApplied()).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        assertThat(row.getFailedRules()).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        assertThat(row.getFailedRuleDetails()).isEqualTo(expectedDetails);
    }

    // TC-API-056 | BR-002, FR-004, FR-006, AC-003 | ASSUMPTION-S1-04, ASSUMPTION-API-05
    @Test
    @DisplayName("TC-API-056 unapproved organization => 201 Rejected, High, failedRules BR-002")
    void tcApi056UnapprovedOrganization() throws Exception {
        String token = login();

        postSubmission(token, submissionBody("15000", "Unknown Charity", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.riskLevel").value("High"))
                .andExpect(jsonPath("$.failedRules").value("BR-002"))
                .andExpect(jsonPath("$.failedRuleDetails").value(ORG_DETAIL));
    }

    // TC-API-058 | BR-004, AC-010 | BRD BR-004 (500001 fails) | ASSUMPTION-001
    @Test
    @DisplayName("TC-API-058 annual total 500001 end to end => Rejected, failedRules BR-004")
    void tcApi058AnnualTotal500001() throws Exception {
        insertRow("seed-1", "test-admin", "475001", "Approved", LocalDate.of(2026, 3, 1));
        String token = login();

        postSubmission(token, submissionBody("25000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-004"))
                .andExpect(jsonPath("$.failedRuleDetails").value(ANNUAL_DETAIL));
    }

    // TC-API-059 | BR-004, AC-010 | BRD BR-004 (exactly 500000 passes) | ASSUMPTION-001
    @Test
    @DisplayName("TC-API-059 annual total exactly 500000 end to end => Approved")
    void tcApi059AnnualTotalExactly500000() throws Exception {
        insertRow("seed-1", "test-admin", "475000", "Approved", LocalDate.of(2026, 3, 1));
        String token = login();

        postSubmission(token, submissionBody("25000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"))
                .andExpect(jsonPath("$.riskLevel").value("Low"))
                .andExpect(jsonPath("$.failedRules").value(""));
    }

    // TC-API-060 | BR-004, AC-010 | BRD BR-004 (calendar year) | ASSUMPTION-001, ASSUMPTION-API-09
    @Test
    @DisplayName("TC-API-060 approved row dated 2026-01-01 counts for a 2026-01-01 submission")
    void tcApi060FirstDayOfYearCounts() throws Exception {
        clock.set(Instant.parse("2026-01-01T10:00:00Z"));
        insertRow("seed-1", "test-admin", "490000", "Approved", LocalDate.of(2026, 1, 1));
        String token = login();

        postSubmission(token, submissionBody("20000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-004"));
    }

    // TC-API-061 | BR-004, AC-010 | BRD BR-004 (calendar year) | ASSUMPTION-001, ASSUMPTION-API-09
    @Test
    @DisplayName("TC-API-061 approved row dated 2027-01-01 is not counted for a 2026-12-31 submission")
    void tcApi061NextJanuaryFirstNotCounted() throws Exception {
        clock.set(Instant.parse("2026-12-31T10:00:00Z"));
        insertRow("seed-1", "test-admin", "490000", "Approved", LocalDate.of(2027, 1, 1));
        String token = login();

        postSubmission(token, submissionBody("20000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"))
                .andExpect(jsonPath("$.failedRules").value(""));
    }

    // TC-API-062 | BR-001, FR-004, AC-007 | BRD BR-001 (exactly 25000 passes)
    @Test
    @DisplayName("TC-API-062 POST exactly 25000 => 201 Approved, Low")
    void tcApi062Exactly25000Approved() throws Exception {
        String token = login();

        postSubmission(token, submissionBody("25000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"))
                .andExpect(jsonPath("$.riskLevel").value("Low"))
                .andExpect(jsonPath("$.failedRules").value(""));
    }

    // TC-API-063 | BR-001, FR-005, AC-007 | BRD BR-001; OAS rejectedBr001 example
    @Test
    @DisplayName("TC-API-063 POST 25001 => 201 Rejected, failedRules BR-001 with exact detail")
    void tcApi063Amount25001Rejected() throws Exception {
        String token = login();

        postSubmission(token, submissionBody("25001", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-001"))
                .andExpect(jsonPath("$.failedRuleDetails").value(AMOUNT_DETAIL));
    }

    // TC-API-065 | NFR-001, BR-006, AC-009 | BRD NFR-001 (same input, same outcome)
    @Test
    @DisplayName("TC-API-065 same input submitted twice => identical outcome, rulesApplied, failedRules, details")
    void tcApi065SameInputSameOutcome() throws Exception {
        String token = login();
        String body = submissionBody("30000", "Unknown Charity", "disaster relief");

        Map<String, Object> first = submitAndRead(token, body);
        Map<String, Object> second = submitAndRead(token, body);

        assertThat(first.get("id")).isNotEqualTo(second.get("id"));
        first.remove("id");
        second.remove("id");
        assertThat(second).isEqualTo(first);
        assertThat(first.get("outcome")).isEqualTo("Rejected");
        assertThat(first.get("rulesApplied")).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        assertThat(first.get("failedRules")).isEqualTo("BR-001,BR-002");
    }

    // TC-API-070 | BR-005, BR-006, FR-002, AC-009 | OAS GrantSubmissionRequest readOnly properties
    @Test
    @DisplayName("TC-API-070 client-sent outcome, riskLevel, failedRules, donor and date are ignored")
    void tcApi070ClientSentDerivedFieldsIgnored() throws Exception {
        String token = login();
        String body = "{\"amount\":30000,\"organization\":\"Red Cross\",\"purpose\":\"disaster relief\","
                + "\"outcome\":\"Approved\",\"riskLevel\":\"Low\",\"failedRules\":\"\",\"rulesApplied\":\"none\","
                + "\"donorUsername\":\"someone-else\",\"submittedOn\":\"2020-01-01\"}";

        String id = readString(
                postSubmission(token, body)
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.outcome").value("Rejected"))
                        .andExpect(jsonPath("$.failedRules").value("BR-001"))
                        .andExpect(jsonPath("$.rulesApplied").value("BR-001,BR-002,BR-003,BR-004"))
                        .andExpect(jsonPath("$.donorUsername").value("test-admin"))
                        .andExpect(jsonPath("$.submittedOn").value("2026-12-04")),
                "$.id");

        GrantSubmissionEntity row = repository.findById(id).orElseThrow();
        assertThat(row.getOutcome()).isEqualTo("Rejected");
        assertThat(row.getFailedRules()).isEqualTo("BR-001");
        assertThat(row.getRulesApplied()).isEqualTo("BR-001,BR-002,BR-003,BR-004");
        assertThat(row.getDonorUsername()).isEqualTo("test-admin");
        assertThat(row.getSubmittedOn()).isEqualTo(LocalDate.of(2026, 12, 4));
    }

    private Map<String, Object> submitAndRead(String token, String body) throws Exception {
        String json = postSubmission(token, body)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Map<String, Object> parsed = JsonPath.read(json, "$");
        return new LinkedHashMap<>(parsed);
    }
}
