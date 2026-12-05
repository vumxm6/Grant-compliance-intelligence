import { expect, test, type Page } from "@playwright/test";

// SP-09 journey against the live stack (UI on E2E_BASE_URL, API reachable through the Next.js /api rewrite).
// Credentials are read from the environment; no value is stored in the repository.
// Amounts and expected outcomes come from the contract examples and the API integration tests
// (grant-compliance-v1.yaml: valid 15000 -> Approved/Low; 30000 -> Rejected BR-001, High per ASSUMPTION-API-05).
// Note: BR-004 counts Approved grants per calendar year in the API store; repeated runs add 15000 and 25000 each time.
const user = process.env.E2E_USER;
const password = process.env.E2E_PASSWORD;

const L = {
  username: "[Username]",
  password: "[Password]",
  login: "[Login]",
  loginFailed: "[Label: login failed message]",
  formTitle: "[Form title]",
  amount: "[Grant amount]",
  organization: "[Grantee organization]",
  purpose: "[Purpose]",
  submit: "[Submit]",
};

test.beforeEach(() => {
  test.skip(!user || !password, "E2E_USER and E2E_PASSWORD must be set");
});

async function logIn(page: Page, u: string, p: string) {
  await page.goto("/");
  await page.getByLabel(L.username).fill(u);
  await page.getByLabel(L.password).fill(p);
  await page.getByRole("button", { name: L.login }).click();
}

async function submitGrant(page: Page, amount: string, organization: string, purpose: string) {
  await page.getByLabel(L.amount).fill(amount);
  await page.getByLabel(L.organization).fill(organization);
  await page.getByLabel(L.purpose).fill(purpose);
  await page.getByRole("button", { name: L.submit }).click();
}

test("TC-UI-026 valid login shows the grant form (FR-001, AC-001, AC-011)", async ({ page }) => {
  await logIn(page, user!, password!);
  await expect(page.getByRole("heading", { level: 1, name: L.formTitle })).toBeVisible();
});

test("TC-UI-027 wrong credential shows the login failure slot and stays on login (FR-001, AC-011)", async ({ page }) => {
  await logIn(page, user!, `${password!}-wrong`);
  await expect(page.getByTestId("login-error")).toHaveText(L.loginFailed);
  await expect(page.getByLabel(L.username)).toBeVisible();
});

test("TC-UI-028 valid grant 15000 shows Approved and Low, no failed rules (FR-002, FR-004, FR-006, AC-002, AC-014, BR-010)", async ({ page }) => {
  await logIn(page, user!, password!);
  await submitGrant(page, "15000", "Red Cross", "disaster relief");
  await expect(page.getByTestId("outcome")).toHaveText("Approved");
  await expect(page.getByTestId("risk-level")).toHaveText("Low");
  await expect(page.getByTestId("failed-rules")).toHaveCount(0);
});

test("TC-UI-029 grant 30000 shows Rejected, High and BR-001 in failed rules (FR-004, FR-005, FR-006, AC-003, BR-001)", async ({ page }) => {
  await logIn(page, user!, password!);
  await submitGrant(page, "30000", "Red Cross", "disaster relief");
  await expect(page.getByTestId("outcome")).toHaveText("Rejected");
  await expect(page.getByTestId("risk-level")).toHaveText("High");
  await expect(page.getByTestId("failed-rules")).toContainText("BR-001");
});

test("TC-UI-030 grant of exactly 25000 is Approved (FR-004, AC-007, BR-001)", async ({ page }) => {
  await logIn(page, user!, password!);
  await submitGrant(page, "25000", "Red Cross", "disaster relief");
  await expect(page.getByTestId("outcome")).toHaveText("Approved");
});

test("TC-UI-031 blank organization shows the field error slot and no result (FR-002)", async ({ page }) => {
  await logIn(page, user!, password!);
  await submitGrant(page, "15000", "", "disaster relief");
  await expect(page.getByTestId("field-error")).toBeVisible();
  await expect(page.getByTestId("result-view")).toHaveCount(0);
});
