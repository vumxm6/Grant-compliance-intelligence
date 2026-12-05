package com.grantcompliance.portal.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Login and authentication filter over HTTP. Cases TC-API-040, 041, 042, 046, 048. Layer IT (H2 + Flyway). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class AuthApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String UNAUTHORIZED_BODY = "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication required\"}";

    @Test
    @DisplayName("TC-API-040 login success => 200 token, token works as bearer")
    void tcApi040LoginSuccess() throws Exception {
        String body = "{\"username\":\"test-admin\",\"password\":\"test-fixture-secret\"}";

        String json = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");

        assertThat(token).isNotBlank();
        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("TC-API-041 wrong credential => 401 UNAUTHORIZED, no token field")
    void tcApi041WrongCredential() throws Exception {
        String body = "{\"username\":\"test-admin\",\"password\":\"wrong-value\"}";

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    @DisplayName("TC-API-042 protected endpoint without or with a bad token => 401")
    void tcApi042ProtectedEndpointNeedsToken() throws Exception {
        mockMvc.perform(get("/api/v1/grant-submissions"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(UNAUTHORIZED_BODY));
        mockMvc.perform(get("/api/v1/grant-submissions").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(UNAUTHORIZED_BODY));
    }

    @Test
    @DisplayName("TC-API-046 blank username => 400 VALIDATION_ERROR")
    void tcApi046BlankUsername() throws Exception {
        String body = "{\"username\":\"\",\"password\":\"test-fixture-secret\"}";

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("Invalid fields: username"));
    }

    @Test
    @DisplayName("TC-API-048 extraction and explanation without token => 401")
    void tcApi048ExtractionAndExplanationNeedToken() throws Exception {
        long rowsBefore = repository.count();
        String sentence = "{\"text\":\"I want to donate $15,000 to Red Cross for disaster relief.\"}";

        postJson("/api/v1/grant-extractions", null, sentence)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mockMvc.perform(post("/api/v1/grant-submissions/any-id/explanation"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        assertThat(repository.count()).isEqualTo(rowsBefore);
    }
}
