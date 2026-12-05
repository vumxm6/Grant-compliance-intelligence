package com.grantcompliance.portal.security;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * In-memory opaque bearer token store (no expiry, no logout).
 *
 * <p>behavior_id: FR-001 | source: design contract ASSUMPTION-API-07 (DQ-API-03) | confidence:
 * assumption.
 */
@Component
public class TokenStore {

    private static final int TOKEN_BYTES = 32;

    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, String> tokens = new ConcurrentHashMap<>();

    public String issue(String username) {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.put(token, username);
        return token;
    }

    public Optional<String> resolve(String token) {
        if (token == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(tokens.get(token));
    }
}
