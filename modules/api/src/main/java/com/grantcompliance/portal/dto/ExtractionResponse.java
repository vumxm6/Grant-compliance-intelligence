package com.grantcompliance.portal.dto;

import java.math.BigDecimal;

/**
 * Extracted grant fields; any part may be null when not found (DQ-010 open). behavior_id: FR-010 /
 * AC-005 / BR-008 | source: BRD section 6 FR-010 | confidence: derived.
 */
public record ExtractionResponse(BigDecimal amount, String organization, String purpose) {
}
