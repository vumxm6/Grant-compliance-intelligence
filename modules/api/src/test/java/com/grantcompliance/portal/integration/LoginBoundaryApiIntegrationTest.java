package com.grantcompliance.portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

/** Login boundary cases TC-API-053 and TC-API-068 (FR-001, NFR-004, AC-011). Layer IT (H2 + Flyway). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSupportConfig.class)
@TestPropertySource(properties = {
        "grantcompliance.auth.username=test-admin",
        "grantcompliance.auth.password=test-fixture-secret",
        "spring.datasource.url=jdbc:h2:mem:it-default;DB_CLOSE_DELAY=-1"})
class LoginBoundaryApiIntegrationTest extends AbstractApiIntegrationTest {

    private static final String WRONG_VALUE = "wrong-fixture-value";

    private ListAppender<ILoggingEvent> appender;
    private Logger rootLogger;

    @BeforeEach
    void attachAppender() {
        rootLogger = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        appender = new ListAppender<>();
        appender.start();
        rootLogger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
        rootLogger.detachAppender(appender);
        appender.stop();
    }

    private static String loginBody(String password) {
        return "{\"username\":\"test-admin\",\"password\":\"" + password + "\"}";
    }

    // TC-API-053 | FR-001, AC-011 | BRD FR-001; OAS login/LoginRequest | ASSUMPTION-API-08
    @Test
    @DisplayName("TC-API-053 login with blank or whitespace password => 400 VALIDATION_ERROR, no token")
    void tcApi053BlankPasswordRejected() throws Exception {
        for (String password : new String[] {"", "   "}) {
            mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(loginBody(password)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.message").value("Invalid fields: password"))
                    .andExpect(jsonPath("$.token").doesNotExist());
        }
    }

    // TC-API-068 | NFR-004, AC-011 | BRD NFR-004; OAS info.description (errors never carry credentials)
    @Test
    @DisplayName("TC-API-068 failed login: 401 body and every log line never contain the submitted password")
    void tcApi068FailedLoginNeverEchoesPassword() throws Exception {
        // Proves the appender really captures root-logger output (guards against a vacuous pass).
        LoggerFactory.getLogger(LoginBoundaryApiIntegrationTest.class).info("appender-probe");

        String body = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(WRONG_VALUE)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        assertThat(body).doesNotContain(WRONG_VALUE);
        StringBuilder logs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
            logs.append(event.getFormattedMessage()).append('\n');
            if (event.getThrowableProxy() != null) {
                logs.append(ThrowableProxyUtil.asString(event.getThrowableProxy())).append('\n');
            }
        }
        assertThat(logs.toString()).contains("appender-probe").doesNotContain(WRONG_VALUE);
    }
}
