import { expect, test } from "./fixtures/auth";
import scenarios from "./data/scenarios.json";

// TC-UI-057 / TC-UI-058: Rejected journeys. Rejected grants do not count toward the BR-004 annual total.

test("TC-UI-057 unapproved organization => Rejected, High, BR-002 and not BR-001 (BR-002, FR-004, FR-005, AC-003)", async ({ loggedIn }) => {
  const s = scenarios.rejectedUnapprovedOrganization;
  await loggedIn.grantForm.submit(s.grant);
  await expect(loggedIn.result.outcome).toHaveText(s.expected.outcome);
  await expect(loggedIn.result.riskLevel).toHaveText(s.expected.riskLevel);
  for (const id of s.expected.failedRulesContain) await expect(loggedIn.result.failedRules).toContainText(id);
  for (const id of s.expected.failedRulesNotContain) await expect(loggedIn.result.failedRules).not.toContainText(id);
});

test("TC-UI-058 purpose with Politics => Rejected, High, BR-003 and not BR-001 (BR-003, FR-005, AC-013)", async ({ loggedIn }) => {
  const s = scenarios.rejectedPoliticalPurpose;
  await loggedIn.grantForm.submit(s.grant);
  await expect(loggedIn.result.outcome).toHaveText(s.expected.outcome);
  await expect(loggedIn.result.riskLevel).toHaveText(s.expected.riskLevel);
  for (const id of s.expected.failedRulesContain) await expect(loggedIn.result.failedRules).toContainText(id);
  for (const id of s.expected.failedRulesNotContain) await expect(loggedIn.result.failedRules).not.toContainText(id);
});
