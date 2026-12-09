import { expect, test } from '@playwright/test';

test('the home page opens, in French, under the name Éphémère', async ({ page }) => {
  await page.goto('/');

  await expect(page).toHaveTitle('Éphémère');
  await expect(page.locator('html')).toHaveAttribute('lang', 'fr');
});
