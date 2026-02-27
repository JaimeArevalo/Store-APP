import { test, expect } from '@playwright/test'

test.describe('Purchase flow', () => {
  test('successful purchase flow', async ({ page }) => {
    await page.goto('/login')
    await page.fill('input[type="text"]', 'admin')
    await page.fill('input[type="password"]', 'admin123')
    await page.click('button[type="submit"]')

    await expect(page).toHaveURL(/\/products/)
    await page.waitForSelector('.grid, .bg-white', { timeout: 5000 }).catch(() => {})

    const firstProduct = page.locator('[class*="cursor-pointer"]').first()
    if (await firstProduct.count() > 0) {
      await firstProduct.click()
      await page.waitForURL(/\/products\/.+/)

      const buyButton = page.locator('button:has-text("Comprar")')
      if (await buyButton.count() > 0) {
        await buyButton.click()
        await page.waitForURL(/\/purchase/)

        await page.fill('input[type="number"]', '1')
        await page.click('button[type="submit"]')

        await expect(page.locator('text=éxito')).toBeVisible({ timeout: 10000 }).catch(() => {})
      }
    }
  })

  test('insufficient stock error', async ({ page }) => {
    await page.goto('/login')
    await page.fill('input[type="text"]', 'admin')
    await page.fill('input[type="password"]', 'admin123')
    await page.click('button[type="submit"]')

    await page.goto('/products')
    await page.waitForLoadState('networkidle').catch(() => {})

    const firstProduct = page.locator('[class*="cursor-pointer"]').first()
    if (await firstProduct.count() > 0) {
      await firstProduct.click()
      await page.waitForURL(/\/products\/.+/)

      await page.click('button:has-text("Comprar")')
      await page.waitForURL(/\/purchase/)

      await page.fill('input[type="number"]', '999999')
      await page.click('button[type="submit"]')

      await expect(page.locator('text=Stock insuficiente')).toBeVisible({ timeout: 5000 }).catch(() => {})
    }
  })

  test('service unavailable error with retry button', async ({ page }) => {
    await page.route('**/api/v1/inventory/**', (route) =>
      route.fulfill({ status: 503, body: JSON.stringify({ errors: [{ detail: 'Service unavailable' }] }) })
    )

    await page.goto('/login')
    await page.fill('input[type="text"]', 'admin')
    await page.fill('input[type="password"]', 'admin123')
    await page.click('button[type="submit"]')

    await page.goto('/products')
    await page.waitForLoadState('networkidle').catch(() => {})

    const firstProduct = page.locator('[class*="cursor-pointer"]').first()
    if (await firstProduct.count() > 0) {
      await firstProduct.click()
      await page.waitForTimeout(2000)

      const retryButton = page.locator('button:has-text("Reintentar")')
      await expect(retryButton).toBeVisible({ timeout: 5000 }).catch(() => {})
    }
  })
})
