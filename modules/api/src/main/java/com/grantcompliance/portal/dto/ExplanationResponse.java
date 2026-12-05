package com.grantcompliance.portal.dto;

/**
 * Rejection explanation. behavior_id: FR-007 / AC-004 | source: BRD section 6 FR-007 | confidence:
 * derived.
 */
public record ExplanationResponse(String submissionId, String explanation) {
}
