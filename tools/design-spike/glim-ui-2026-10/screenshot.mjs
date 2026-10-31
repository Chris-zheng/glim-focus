import { chromium } from '/tmp/glim-design-tools/node_modules/playwright/index.mjs';
import { pathToFileURL } from 'node:url';
import path from 'node:path';

const here = path.dirname(new URL(import.meta.url).pathname);
const html = path.join(here, 'prototype.html');
const out = path.join(here, 'screenshots');
const browser = await chromium.launch({ channel: 'chrome', headless: true });
const page = await browser.newPage({ viewport: { width: 1920, height: 1120 }, deviceScaleFactor: 1 });
const errors = [];
page.on('pageerror', e => errors.push(String(e)));
page.on('console', m => { if (m.type() === 'error') errors.push(m.text()); });
for (const dir of ['a', 'b', 'c']) {
  await page.goto(pathToFileURL(html).href + `?dir=${dir}`, { waitUntil: 'load' });
  await page.waitForFunction(() => window.__ready === true);
  await page.waitForTimeout(500);
  await page.screenshot({ path: path.join(out, `direction-${dir}-board.png`), fullPage: true });
  const phones = page.locator('.phone');
  const count = await phones.count();
  const names = ['home', 'focus', 'settlement', 'diary', 'share'];
  for (let i = 0; i < count; i++) {
    await phones.nth(i).screenshot({ path: path.join(out, `${dir}-0${i + 1}-${names[i]}.png`) });
  }
  const title = await page.locator('#title').innerText();
  console.log(`direction ${dir}: ${title}, phones=${count}`);
}
await browser.close();
