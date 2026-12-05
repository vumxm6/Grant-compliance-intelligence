import { expect, test } from "./fixtures/auth";
import scenarios from "./data/scenarios.json";

// TC-UI-059 requires a FRESH API process: BR-004 accumulates Approved grants per calendar year for the single admin account.
// Run alone: npx playwright test e2e/annual-limit.spec.ts --grep @fresh-db

test("TC-UI-059 @fresh-db 20 x 25000 Approved then 1 => Rejected BR-004 and not BR-001 (BR-004, FR-005, AC-010)", async ({ loggedIn }) => {
  const s = scenarios.annualLimit;
  for (let i = 1; i <= s.approvedRuns; i++) {
    await loggedIn.grantForm.submit(s.approvedGrant);
    await expect(loggedIn.result.outcome, `submission ${i}`).toHaveText(s.expectedApproved.outcome);
  }
  await loggedIn.grantForm.submit(s.overLimitGrant);
  await expect(loggedIn.result.outcome).toHaveText(s.expectedOverLimit.outcome);
  for (const id of s.expectedOverLimit.failedRulesContain) await expect(loggedIn.result.failedRules).toContainText(id);
  for (const id of s.expectedOverLimit.failedRulesNotContain) await expect(loggedIn.result.failedRules).not.toContainText(id);
});
