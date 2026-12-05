package com.grantcompliance.portal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grantcompliance.portal.config.AuthProperties;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.security.TokenStore;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** AuthService supporting tests (FR-001, ASSUMPTION-API-07). Fixture credential values only. */
class AuthServiceTest {

    private final TokenStore tokenStore = new TokenStore();
    private final AuthProperties properties = new AuthProperties();
    private final AuthService service = new AuthService(properties, tokenStore);

    AuthServiceTest() {
        properties.setUsername("test-admin");
        properties.setPassword("test-fixture-secret");
    }

    @Test
    @DisplayName("FR-001 supporting: matching credential issues a token that resolves to the username")
    void matchingCredentialIssuesToken() {
        String token = service.login("test-admin", "test-fixture-secret");

        assertThat(token).isNotBlank();
        assertThat(tokenStore.resolve(token)).contains("test-admin");
    }

    @Test
    @DisplayName("FR-001 supporting: wrong password or wrong username => 401 Invalid credentials")
    void wrongCredentialIsRefused() {
        assertThatThrownBy(() -> service.login("test-admin", "wrong-value")).isInstanceOfSatisfying(ApiException.class, ex -> {
            assertThat(ex.getStatus().value()).isEqualTo(401);
            assertThat(ex.getCode()).isEqualTo("UNAUTHORIZED");
            assertThat(ex.getMessage()).isEqualTo("Invalid credentials");
        });
        assertThatThrownBy(() -> service.login("someone-else", "test-fixture-secret"))
                .isInstanceOf(ApiException.class);
    }

    @Test
    @DisplayName("NFR-004 supporting: unconfigured credential never authenticates")
    void unconfiguredCredentialNeverMatches() {
        AuthService unconfigured = new AuthService(new AuthProperties(), tokenStore);

        assertThatThrownBy(() -> unconfigured.login("test-admin", "test-fixture-secret"))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> unconfigured.login(null, null)).isInstanceOf(ApiException.class);
    }
}
