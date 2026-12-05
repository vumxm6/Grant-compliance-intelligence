package com.grantcompliance.portal.ai;

import java.math.BigDecimal;

/**
 * Fields extracted from free text; a missing part is null (DQ-010 open). behavior_id: FR-010 /
 * AC-005 | source: BRD section 6 FR-010 | confidence: derived.
 */
public record ExtractedGrantFields(BigDecimal amount, String organization, String purpose) {
}
