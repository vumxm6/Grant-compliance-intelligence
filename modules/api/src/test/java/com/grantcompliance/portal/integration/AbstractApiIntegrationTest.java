package com.grantcompliance.portal.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.grantcompliance.portal.config.ApplicationBeans;
import com.grantcompliance.portal.entity.GrantSubmissionEntity;
import com.grantcompliance.portal.repository.GrantSubmissionRepository;
import com.grantcompliance.portal.support.MutableClock;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Shared helpers for the HTTP integration tests (H2 + Flyway, MockMvc). Concrete subclasses declare their own
 * Spring annotations. The login values are test fixtures supplied through test properties only.
 */
abstract class AbstractApiIntegrationTest {

    static final String FIXTURE_USERNAME = "test-admin";
    static final String FIXTURE_PASSWORD = "test-fixture-secret";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected GrantSubmissionRepository repository;

    @Autowired
    protected MutableClock clock;

    @Autowired
    private ApplicationContext applicationContext;

    @BeforeEach
    void resetSharedState() {
        // Plain unit tests may have replaced the static bridge; restore it for this context.
        ApplicationBeans.setContext(applicationContext);
        repository.deleteAll();
        clock.set(TestSupportConfig.DEFAULT_INSTANT);
    }

    protected String login() throws Exception {
        String body = "{\"username\":\"" + FIXTURE_USERNAME + "\",\"password\":\"" + FIXTURE_PASSWORD + "\"}";
        String json = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    protected ResultActions postJson(String uri, String token, String body) throws Exception {
        var request = post(uri).contentType(MediaType.APPLICATION_JSON).content(body);
        if (token != null) {
            request = request.header("Authorization", "Bearer " + token);
        }
        return mockMvc.perform(request);
    }

    protected ResultActions postSubmission(String token, String body) throws Exception {
        return postJson("/api/v1/grant-submissions", token, body);
    }

    protected static String submissionBody(String amount, String organization, String purpose) {
        return "{\"amount\":" + amount + ",\"organization\":\"" + organization + "\",\"purpose\":\"" + purpose + "\"}";
    }

    protected static String readString(ResultActions actions, String jsonPath) throws Exception {
        String json = actions.andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, jsonPath);
    }

    /** Inserts a pre-existing row (all NOT NULL columns set) directly through the repository. */
    protected void insertRow(String id, String donor, String amount, String outcome, LocalDate submittedOn) {
        GrantSubmissionEntity entity = new GrantSubmissionEntity();
        entity.setId(id);
        entity.setAmount(new BigDecimal(amount));
        entity.setOrganization("Red Cross");
        entity.setPurpose("seeded history");
        entity.setDonorUsername(donor);
        entity.setSubmittedOn(submittedOn);
        entity.setOutcome(outcome);
        entity.setRiskLevel(null);
        entity.setRulesApplied("BR-001,BR-002,BR-003,BR-004");
        entity.setFailedRules("");
        entity.setFailedRuleDetails("");
        repository.save(entity);
    }
}
