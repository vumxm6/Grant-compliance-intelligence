package com.grantcompliance.portal.validation;

/**
 * Validation outcome vocabulary.
 *
 * <p>behavior_id: FR-004 / FR-005 | source: artifacts/brd/donor-grant-compliance-portal-BRD-draft.md
 * section 6 FR-004, FR-005 (strings "Approved" / "Rejected") | confidence: explicit.
 */
public enum Outcome {
    APPROVED("Approved"),
    REJECTED("Rejected");

    private final String label;

    Outcome(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
