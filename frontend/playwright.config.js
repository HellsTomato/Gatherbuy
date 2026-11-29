import { defineConfig } from '@playwright/test';

const origin = 'http://localhost:3000';

export default defineConfig({
  testDir: './tests',
  testMatch: '**/*.spec.js',
  timeout: 60_000,
  use: {
    baseURL: origin,
    channel: process.env.PLAYWRIGHT_CHANNEL,
    trace: 'retain-on-failure',
  },
  webServer: {
    command: 'npm run dev',
    url: origin,
    reuseExistingServer: !process.env.CI,
  },
});
