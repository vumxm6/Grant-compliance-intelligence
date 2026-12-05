import { type Locator, type Page } from "@playwright/test";

/** Screen: login (modules/ui/components/LoginForm.tsx). Labels are the bracketed placeholders from lib/copy.ts. */
export class LoginPage {
  readonly page: Page;
  readonly username: Locator;
  readonly password: Locator;
  readonly loginButton: Locator;
  readonly error: Locator;

  constructor(page: Page) {
    this.page = page;
    this.username = page.getByLabel("[Username]");
    this.password = page.getByLabel("[Password]");
    this.loginButton = page.getByRole("button", { name: "[Login]" });
    this.error = page.getByTestId("login-error");
  }

  async goto() {
    await this.page.goto("/");
  }

  async logIn(user: string, password: string) {
    await this.username.fill(user);
    await this.password.fill(password);
    await this.loginButton.click();
  }
}
