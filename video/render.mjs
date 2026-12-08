// Renders bg.html into numbered PNG frames: node render.mjs <bg.html> <outDir> [seconds=24] [fps=24]
// Needs playwright-core in the folder PLAYWRIGHT_DIR names (default: ~/lemo-opuscar, where the lemo-opuscar skill installs it).
import { createRequire } from 'module';
import { mkdirSync } from 'fs';
import { join } from 'path';
import { pathToFileURL } from 'url';
const require = createRequire(join(process.env.PLAYWRIGHT_DIR || join(process.env.USERPROFILE || process.env.HOME, 'lemo-opuscar'), 'package.json'));
const { chromium } = require('playwright-core');

const [page_, out, secs = '24', fps = '24'] = process.argv.slice(2);
mkdirSync(out, { recursive: true });
const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1920, height: 1080 } });
await page.goto(pathToFileURL(page_).href, { waitUntil: 'networkidle' });
await page.evaluate(() => document.fonts.ready);
const n = Number(secs) * Number(fps);
for (let i = 0; i < n; i++) {
  await page.evaluate((t) => window.seek(t), i / Number(fps));
  await page.screenshot({ path: `${out}/f${String(i).padStart(4, '0')}.png` });
  if (i % 48 === 0) console.log(`frame ${i}/${n}`);
}
await browser.close();
console.log('done', n);
