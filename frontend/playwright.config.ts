import { defineConfig, devices } from '@playwright/test';

// End-to-end tests run against the production build (npm run e2e builds it first), served as it will be shipped.
const PORT = 4300;
const BASE_URL = `http://127.0.0.1:${PORT}`;
const isCi = Boolean(process.env['CI']);

export default defineConfig({
  testDir: 'e2e',
  forbidOnly: isCi,
  reporter: 'list',
  use: {
    baseURL: BASE_URL,
    // Kept only when a test fails, so that nothing is stored otherwise. Tests use fictitious data only:
    // a trace records the pages, and must never hold a real message (CLAUDE.md, rule 1).
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'] } },
    { name: 'mobile', use: { ...devices['Pixel 7'] } },
  ],
  webServer: {
    command: `node e2e/serve-build.mjs ${PORT}`,
    url: BASE_URL,
    reuseExistingServer: !isCi,
  },
});
