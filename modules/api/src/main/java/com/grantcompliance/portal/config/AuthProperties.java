package com.grantcompliance.portal.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Mock-login credential configuration. Intentionally has NO default values; startup fails when
 * unset (NFR-004).
 *
 * <p>behavior_id: FR-001 / NFR-004 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md
 * section 6 FR-001, NFR-004; design contract ASSUMPTION-API-07 | confidence: derived.
 */
@Validated
@ConfigurationProperties(prefix = "grantcompliance.auth")
public class AuthProperties {

    // Rejects blank and any value still an unresolved "${...}" placeholder (NFR-004, DQ-006).
    @NotBlank(message = "GRANT_AUTH_USERNAME must be set")
    @Pattern(regexp = "^(?!\\$\\{).*$", message = "GRANT_AUTH_USERNAME must be set")
    private String username;

    @NotBlank(message = "GRANT_AUTH_PASSWORD must be set")
    @Pattern(regexp = "^(?!\\$\\{).*$", message = "GRANT_AUTH_PASSWORD must be set")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
