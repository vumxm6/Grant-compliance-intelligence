import { type Locator, type Page } from "@playwright/test";

/** Screen: grant form (modules/ui/components/GrantForm.tsx). */
export class GrantFormPage {
  readonly page: Page;
  readonly title: Locator;
  readonly amount: Locator;
  readonly organization: Locator;
  readonly purpose: Locator;
  readonly submitButton: Locator;
  readonly fieldError: Locator;

  constructor(page: Page) {
    this.page = page;
    this.title = page.getByRole("heading", { level: 1, name: "[Form title]" });
    this.amount = page.getByLabel("[Grant amount]");
    this.organization = page.getByLabel("[Grantee organization]");
    this.purpose = page.getByLabel("[Purpose]");
    this.submitButton = page.getByRole("button", { name: "[Submit]" });
    this.fieldError = page.getByTestId("field-error");
  }

  async submit(grant: { amount: string; organization: string; purpose: string }) {
    await this.amount.fill(grant.amount);
    await this.organization.fill(grant.organization);
    await this.purpose.fill(grant.purpose);
    await this.submitButton.click();
  }
}
