import type { GrantSubmissionResponse } from "@/lib/api/types";

// Obviously fake fixture values. Shapes follow the contract examples in grant-compliance-v1.yaml.
// The ONLY literal the NFR-004 guard (credentials.test.ts) allows to be assigned to a credential-like key.
export const FAKE_CREDENTIAL_MARKER = "fixture-not-a-real-password";
export const FAKE_USER = "fixture-user";
export const FAKE_PASSWORD = FAKE_CREDENTIAL_MARKER;
export const FAKE_WRONG_PASSWORD = FAKE_CREDENTIAL_MARKER + "-wrong";
export const FAKE_TOKEN = "fixture-opaque-token";

export const approvedResult: GrantSubmissionResponse = {
  id: "00000000-0000-4000-8000-000000000001",
  amount: 15000,
  organization: "Red Cross",
  purpose: "disaster relief",
  donorUsername: FAKE_USER,
  submittedOn: "2026-12-04",
  outcome: "Approved",
  riskLevel: "Low",
  rulesApplied: "BR-001,BR-002,BR-003,BR-004",
  failedRules: "",
  failedRuleDetails: "",
};

export const rejectedResult: GrantSubmissionResponse = {
  ...approvedResult,
  id: "00000000-0000-4000-8000-000000000002",
  amount: 30000,
  outcome: "Rejected",
  riskLevel: "High",
  failedRules: "BR-001",
  failedRuleDetails: "Grant amount must be less than or equal to 25000",
};

export function jsonResponse(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}
