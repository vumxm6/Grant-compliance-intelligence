package com.grantcompliance.portal.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Natural-language extraction request. behavior_id: FR-010 / AC-005 | source: BRD section 6 FR-010 |
 * confidence: derived.
 */
public record ExtractionRequest(@NotBlank String text) {
}
