package com.grantcompliance.portal.integration;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/** NFR-002 / BR-004: the annual limit comes from configuration. Case TC-API-044. Layer IT (limit property = 1000). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "grantcompliance.rules.annual-donor-limit=1000",
        "spring.datasource.url=jdbc:h2:mem:it-limit;DB_CLOSE_DELAY=-1"})
class RulesLimitApiIntegrationTest extends AbstractApiIntegrationTest {

    @Test
    @DisplayName("TC-API-044 annual limit read from property: limit 1000 moves the boundary")
    void tcApi044LimitComesFromProperty() throws Exception {
        String token = login();

        postSubmission(token, submissionBody("1000", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Approved"));
        postSubmission(token, submissionBody("1", "Red Cross", "disaster relief"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-004"))
                .andExpect(jsonPath("$.failedRuleDetails").value("Annual donor limit of 1000 would be exceeded"));
    }
}
