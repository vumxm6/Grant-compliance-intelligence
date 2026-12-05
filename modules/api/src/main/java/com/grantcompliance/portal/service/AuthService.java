package com.grantcompliance.portal.service;

import com.grantcompliance.portal.config.AuthProperties;
import com.grantcompliance.portal.exception.ApiException;
import com.grantcompliance.portal.security.TokenStore;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Service;

/**
 * Mock login against the configured single credential; constant-time comparison.
 *
 * <p>behavior_id: FR-001 / AC-011 / NFR-004 | source:
 * artifacts/brd/donor-grant-compliance-portal-BRD-draft.md section 6; design contract
 * ASSUMPTION-API-07 (DQ-API-03) | confidence: derived. The credential is never logged.
 */
@Service
public class AuthService {

    private final AuthProperties properties;
    private final TokenStore tokenStore;

    public AuthService(AuthProperties properties, TokenStore tokenStore) {
        this.properties = properties;
        this.tokenStore = tokenStore;
    }

    public String login(String username, String password) {
        boolean userOk = equalsConstantTime(properties.getUsername(), username);
        boolean passOk = equalsConstantTime(properties.getPassword(), password);
        if (!(userOk & passOk)) {
            throw ApiException.unauthorized("Invalid credentials");
        }
        return tokenStore.issue(username);
    }

    private static boolean equalsConstantTime(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
