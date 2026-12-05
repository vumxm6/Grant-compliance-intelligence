package com.grantcompliance.portal.security;

import com.grantcompliance.portal.exception.ApiException;

/**
 * Per-request holder of the authenticated donor username (the single mock login).
 *
 * <p>behavior_id: FR-001 | source: design contract ASSUMPTION-API-07 | confidence: assumption.
 */
public final class CurrentDonor {

    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private CurrentDonor() {
    }

    public static void set(String username) {
        HOLDER.set(username);
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static String require() {
        String value = HOLDER.get();
        if (value == null) {
            throw ApiException.unauthorized("Authentication required");
        }
        return value;
    }
}
