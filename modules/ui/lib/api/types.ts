// Hand-written from contracts/openapi/grant-compliance-v1.yaml (info.version 1.0.0). Not generated.
// `npm run gen:api-types` is the generator entry point; it has not been run for this file.

export type ErrorCode =
  | "VALIDATION_ERROR"
  | "UNAUTHORIZED"
  | "NOT_FOUND"
  | "NOT_REJECTED"
  | "AI_UNAVAILABLE"
  | "INTERNAL_ERROR";

/** components.schemas.ErrorResponse */
export interface ErrorResponse {
  code: ErrorCode;
  message: string;
}

/** components.schemas.LoginRequest */
export interface LoginRequest {
  username: string;
  password: string;
}

/** components.schemas.LoginResponse */
export interface LoginResponse {
  token: string;
}

/** components.schemas.GrantSubmissionRequest (client inputs only; the other properties are readOnly) */
export interface GrantSubmissionRequest {
  amount: number;
  organization: string;
  purpose: string;
}

export type Outcome = "Approved" | "Rejected";
export type RiskLevel = "Low" | "High";

/** components.schemas.GrantSubmissionResponse */
export interface GrantSubmissionResponse {
  id: string;
  amount: number;
  organization: string;
  purpose: string;
  donorUsername: string;
  /** ISO-8601 calendar date */
  submittedOn: string;
  outcome: Outcome;
  /** null or absent when AI was unavailable on a Rejected grant (DQ-API-02) */
  riskLevel?: RiskLevel | null;
  rulesApplied: string;
  /** comma-separated rule ids; empty string when none */
  failedRules: string;
  /** messages joined by "; " in the same order as failedRules; empty string when none */
  failedRuleDetails: string;
}
