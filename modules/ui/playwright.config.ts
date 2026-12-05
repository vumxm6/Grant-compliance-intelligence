import { defineConfig } from "@playwright/test";

// The application stack must already be running (bash scripts/run-local-stack.sh; scripts/verify-stack-health.sh).
// Credentials come from E2E_USER and E2E_PASSWORD (no values stored in the repository).
export default defineConfig({
  testDir: "./e2e",
  workers: 1,
  fullyParallel: false,
  retries: 0,
  reporter: [["list"]],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? "http://localhost:3000",
    channel: "chrome", // browser download may be blocked; use the installed Chrome
    trace: "retain-on-failure",
  },
});
