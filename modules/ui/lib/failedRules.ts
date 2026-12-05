export interface FailedRule {
  id: string;
  detail: string;
}

/**
 * Pairs failedRules (comma-separated ids) with failedRuleDetails (messages joined by "; ", same order).
 * Mirrors the API's documented encoding (contract, GrantSubmissionResponse); adds no rule semantics.
 */
export function parseFailedRules(failedRules: string, failedRuleDetails: string): FailedRule[] {
  if (failedRules.trim() === "") {
    return [];
  }
  const ids = failedRules.split(",");
  const details = failedRuleDetails.trim() === "" ? [] : failedRuleDetails.split("; ");
  return ids.map((id, i) => ({ id: id.trim(), detail: details[i] ?? "" }));
}
