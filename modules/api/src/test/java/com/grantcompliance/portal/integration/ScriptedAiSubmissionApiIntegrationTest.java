package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grantcompliance.portal.ai.AiGateway;
import com.grantcompliance.portal.ai.ExtractedGrantFields;
import com.grantcompliance.portal.ai.FailedRuleInfo;
import com.grantcompliance.portal.ai.RiskAssessmentInput;
import com.grantcompliance.portal.ai.RiskLevel;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

/**
 * Submission cases that need a scripted AI gateway (records risk calls, answers a queued sequence).
 * Cases TC-API-057 and TC-API-066. Layer IT (H2 + Flyway, MockMvc).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestSupportConfig.class, ScriptedAiSubmissionApiIntegrationTest.SequencedAiConfig.class})
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-ai-scripted;DB_CLOSE_DELAY=-1"})
class ScriptedAiSubmissionApiIntegrationTest extends AbstractApiIntegrationTest {

    /** Test fake: records every risk call and answers from a queue (High when the queue is empty). */
    static final class SequencedAiGateway implements AiGateway {

        private final Deque<RiskLevel> answers = new ArrayDeque<>();
        private int riskCalls;

        void script(RiskLevel... levels) {
            answers.clear();
            riskCalls = 0;
            answers.addAll(List.of(levels));
        }

        int riskCalls() {
            return riskCalls;
        }

        @Override
        public RiskLevel assessRisk(RiskAssessmentInput input) {
            riskCalls++;
            RiskLevel next = answers.poll();
            return next == null ? RiskLevel.HIGH : next;
        }

        @Override
        public String explainRejection(List<FailedRuleInfo> failedRules) {
            return "scripted explanation";
        }

        @Override
        public ExtractedGrantFields extractGrantFields(String text) {
            return new ExtractedGrantFields(null, null, null);
        }
    }

    @TestConfiguration
    static class SequencedAiConfig {

        @Bean
        @Primary
        SequencedAiGateway sequencedAiGateway() {
            return new SequencedAiGateway();
        }
    }

    @Autowired
    private SequencedAiGateway gateway;

    @BeforeEach
    void resetGateway() {
        gateway.script();
    }

    // TC-API-057 | BR-003, FR-006, AC-013 | BRD BR-003 | ASSUMPTION-S1-05, ASSUMPTION-API-06
    @Test
    @DisplayName("TC-API-057 purpose containing Politics => 201 Rejected, High, failedRules BR-003, no AI risk call")
    void tcApi057PoliticsPurposeRejected() throws Exception {
        gateway.script(RiskLevel.LOW);
        String token = login();

        postSubmission(token, submissionBody("15000", "Red Cross", "Politics fundraising event"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("Rejected"))
                .andExpect(jsonPath("$.failedRules").value("BR-003"))
                .andExpect(jsonPath("$.failedRuleDetails").value("Grants may not fund political activities"))
                .andExpect(jsonPath("$.riskLevel").value("High"));

        assertThat(gateway.riskCalls()).isZero();
    }

    // TC-API-066 | BR-006, NFR-001, AC-009 | BRD BR-006; OAS createGrantSubmission description
    @Test
    @DisplayName("TC-API-066 different AI risk answers => outcome and failedRules unchanged (riskLevel not asserted)")
    void tcApi066DifferentRiskAnswersSameOutcome() throws Exception {
        gateway.script(RiskLevel.LOW, RiskLevel.HIGH);
        String token = login();
        String body = submissionBody("30000", "Red Cross", "disaster relief");

        for (int attempt = 0; attempt < 2; attempt++) {
            postSubmission(token, body)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.outcome").value("Rejected"))
                    .andExpect(jsonPath("$.failedRules").value("BR-001"));
        }
        assertThat(gateway.riskCalls()).isEqualTo(2);
    }
}
