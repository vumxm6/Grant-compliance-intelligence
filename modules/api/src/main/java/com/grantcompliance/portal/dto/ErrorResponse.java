package com.grantcompliance.portal.dto;

/**
 * Error envelope. behavior_id: error envelope | source: design contract ASSUMPTION-API-08 |
 * confidence: assumption.
 */
public record ErrorResponse(String code, String message) {
}
