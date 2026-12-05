package com.grantcompliance.portal.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grantcompliance.portal.exception.ApiException;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** TokenStore, CurrentDonor and AuthenticationFilter supporting tests (FR-001, ASSUMPTION-API-07). */
class SecurityComponentsTest {

    private final TokenStore tokenStore = new TokenStore();
    private final AuthenticationFilter filter = new AuthenticationFilter(tokenStore);

    @AfterEach
    void clearDonor() {
        CurrentDonor.clear();
    }

    @Test
    @DisplayName("FR-001 supporting: issued tokens are distinct and resolve; unknown or null tokens do not")
    void tokenStoreIssuesAndResolves() {
        String first = tokenStore.issue("test-admin");
        String second = tokenStore.issue("test-admin");

        assertThat(first).isNotBlank().isNotEqualTo(second);
        assertThat(tokenStore.resolve(first)).contains("test-admin");
        assertThat(tokenStore.resolve("not-a-real-token")).isEmpty();
        assertThat(tokenStore.resolve(null)).isEmpty();
    }

    @Test
    @DisplayName("FR-001 supporting: CurrentDonor.require fails with 401 until a donor is set")
    void currentDonorRequiresValue() {
        assertThatThrownBy(CurrentDonor::require).isInstanceOfSatisfying(ApiException.class,
                ex -> assertThat(ex.getStatus().value()).isEqualTo(401));

        CurrentDonor.set("test-admin");
        assertThat(CurrentDonor.require()).isEqualTo("test-admin");

        CurrentDonor.clear();
        assertThatThrownBy(CurrentDonor::require).isInstanceOf(ApiException.class);
    }

    @Test
    @DisplayName("FR-001 supporting: valid bearer token sets the donor for the chain and clears it afterwards")
    void validTokenSetsAndClearsDonor() throws ServletException, IOException {
        String token = tokenStore.issue("test-admin");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/grant-submissions");
        request.setRequestURI("/api/v1/grant-submissions");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> seen = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> seen.set(CurrentDonor.require()));

        assertThat(seen.get()).isEqualTo("test-admin");
        assertThat(response.getStatus()).isEqualTo(200);
        assertThatThrownBy(CurrentDonor::require).isInstanceOf(ApiException.class);
    }

    @Test
    @DisplayName("FR-001 supporting: missing or invalid token => 401 body, chain not invoked")
    void invalidTokenIsRefused() throws ServletException, IOException {
        AtomicReference<String> seen = new AtomicReference<>();
        for (String header : new String[] {null, "Bearer not-a-real-token", "Basic abc"}) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/grant-submissions");
            request.setRequestURI("/api/v1/grant-submissions");
            if (header != null) {
                request.addHeader("Authorization", header);
            }
            MockHttpServletResponse response = new MockHttpServletResponse();

            filter.doFilter(request, response, (req, res) -> seen.set("chain-called"));

            assertThat(response.getStatus()).isEqualTo(401);
            assertThat(response.getContentAsString())
                    .isEqualTo("{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentication required\"}");
        }
        assertThat(seen.get()).isNull();
    }

    @Test
    @DisplayName("FR-001 supporting: login URI and non-API URIs bypass the filter")
    void loginAndNonApiUrisAreNotFiltered() throws ServletException, IOException {
        for (String uri : new String[] {"/api/v1/auth/login", "/actuator/health"}) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
            request.setRequestURI(uri);
            MockHttpServletResponse response = new MockHttpServletResponse();
            AtomicReference<String> seen = new AtomicReference<>();

            filter.doFilter(request, response, (req, res) -> seen.set("chain-called"));

            assertThat(seen.get()).isEqualTo("chain-called");
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }
}
