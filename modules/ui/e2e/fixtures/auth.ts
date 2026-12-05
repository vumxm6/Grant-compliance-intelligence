import { test as base } from "@playwright/test";
import { GrantFormPage } from "../pages/GrantFormPage";
import { LoginPage } from "../pages/LoginPage";
import { ResultPage } from "../pages/ResultPage";

// Credentials come from the environment only (E2E_USER / E2E_PASSWORD); no value is stored in the repository.
type Fixtures = {
  loggedIn: { grantForm: GrantFormPage; result: ResultPage };
};

export const test = base.extend<Fixtures>({
  loggedIn: async ({ page }, use, testInfo) => {
    const user = process.env.E2E_USER;
    const password = process.env.E2E_PASSWORD;
    if (!user || !password) {
      testInfo.skip(true, "E2E_USER and E2E_PASSWORD must be set in the environment to run this journey");
      return;
    }
    const login = new LoginPage(page);
    await login.goto();
    await login.logIn(user, password);
    const grantForm = new GrantFormPage(page);
    await grantForm.title.waitFor();
    await use({ grantForm, result: new ResultPage(page) });
  },
});

export { expect } from "@playwright/test";
