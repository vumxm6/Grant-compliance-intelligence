import { type Locator, type Page } from "@playwright/test";

/** Screen: result view (modules/ui/components/ResultView.tsx). */
export class ResultPage {
  readonly page: Page;
  readonly view: Locator;
  readonly outcome: Locator;
  readonly riskLevel: Locator;
  readonly failedRules: Locator;

  constructor(page: Page) {
    this.page = page;
    this.view = page.getByTestId("result-view");
    this.outcome = page.getByTestId("outcome");
    this.riskLevel = page.getByTestId("risk-level");
    this.failedRules = page.getByTestId("failed-rules");
  }
}
