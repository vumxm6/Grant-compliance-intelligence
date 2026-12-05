package com.grantcompliance.portal.ai;

/**
 * Risk vocabulary.
 *
 * <p>behavior_id: FR-006 / AC-012 | source: BRD section 6 FR-006 (values "Low" / "High") |
 * confidence: explicit.
 */
public enum RiskLevel {
    LOW("Low"),
    HIGH("High");

    private final String label;

    RiskLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
