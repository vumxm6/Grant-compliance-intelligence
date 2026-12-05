package com.grantcompliance.portal.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Mock login request. behavior_id: FR-001 | source: BRD section 6 FR-001 | confidence: derived.
 */
public record LoginRequest(@NotBlank String username, @NotBlank String password) {
}
