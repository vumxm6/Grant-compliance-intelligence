package com.grantcompliance.portal.dto;

/**
 * Mock login response (opaque bearer token). behavior_id: FR-001 | source: design contract
 * ASSUMPTION-API-07 | confidence: assumption.
 */
public record LoginResponse(String token) {
}
