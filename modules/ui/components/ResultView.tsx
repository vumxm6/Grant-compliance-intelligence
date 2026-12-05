import { copy } from "@/lib/copy";
import { parseFailedRules } from "@/lib/failedRules";
import type { GrantSubmissionResponse } from "@/lib/api/types";
import { StatusBadge } from "./StatusBadge";

interface ResultViewProps {
  result: GrantSubmissionResponse;
}

/**
 * FR-004, FR-005, FR-006, BR-010. Shows the server result as returned; the UI computes no outcome or risk.
 * Risk slot stays empty when the API returns no risk (DQ-API-02, UIG-05).
 */
export function ResultView({ result }: ResultViewProps) {
  const rejected = result.outcome === "Rejected";
  const failed = rejected ? parseFailedRules(result.failedRules, result.failedRuleDetails) : [];

  return (
    <section className="screen" aria-live="polite" data-testid="result-view">
      <h2 className="screen-title">{copy.resultTitle}</h2>
      <div className="card">
        <div className="result-grid">
          <div>
            <p className="result-label">{copy.outcome}</p>
            <StatusBadge
              testId="outcome"
              text={rejected ? copy.rejected : copy.approved}
              tone={rejected ? "negative" : "positive"}
            />
          </div>
          <div>
            <p className="result-label">{copy.riskLevel}</p>
            <div className="risk-slot" data-testid="risk-slot">
              {result.riskLevel === "Low" || result.riskLevel === "High" ? (
                <StatusBadge
                  testId="risk-level"
                  text={result.riskLevel === "High" ? copy.high : copy.low}
                  tone={result.riskLevel === "High" ? "negative" : "positive"}
                />
              ) : null}
            </div>
          </div>
        </div>
        {rejected && (
          <div>
            <h3 className="result-label">{copy.failedRules}</h3>
            <ul className="failed-rules" data-testid="failed-rules">
              {failed.map((rule) => (
                <li key={rule.id}>
                  <span className="rule-id">{rule.id}</span>
                  {rule.detail !== "" && <span className="rule-detail">{rule.detail}</span>}
                </li>
              ))}
            </ul>
          </div>
        )}
      </div>
    </section>
  );
}
