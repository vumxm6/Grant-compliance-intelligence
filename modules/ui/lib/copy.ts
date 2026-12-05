// Every visible string lives here (rule 04). UIG-01 / DQ-UI-01: only the BRD terms below are real copy;
// every other value is a bracketed placeholder from the SP-09 mockup, not approved copy.
export const copy = {
  // Login (FR-001, AC-001, AC-011)
  loginTitle: "[Login title]",
  username: "[Username]",
  password: "[Password]",
  login: "[Login]",
  loginFailed: "[Label: login failed message]",
  // Grant submission form (FR-002)
  formTitle: "[Form title]",
  grantAmount: "[Grant amount]",
  amountPlaceholder: "[Amount]",
  granteeOrganization: "[Grantee organization]",
  organizationPlaceholder: "[Organization]",
  purpose: "[Purpose]",
  purposePlaceholder: "[Purpose text]",
  submit: "[Submit]",
  fieldError: "[Label: field error message]",
  // Result view (FR-004, FR-005, FR-006) - BRD terms, literal
  resultTitle: "[Result title]",
  outcome: "Outcome",
  riskLevel: "Risk level",
  failedRules: "Failed rules",
  approved: "Approved",
  rejected: "Rejected",
  low: "Low",
  high: "High",
} as const;

/** BRD terms (FR-004..FR-006) that are real copy and not placeholders. */
export const BRD_TERMS = [
  copy.outcome,
  copy.riskLevel,
  copy.failedRules,
  copy.approved,
  copy.rejected,
  copy.low,
  copy.high,
] as const;
