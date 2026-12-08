// Renders reels.html into a 1080x1920, 30 fps MP4 with the Sensei voice and app sounds mixed in.
//   node render.mjs <footageFramesDir> <out.mp4> [--still t1,t2,...]
// footageFramesDir holds f0001.jpg... cut from the owner's demo clip (see README.md here); it stays outside the repo.
import { createRequire } from 'module';
import { mkdirSync, rmSync, readFileSync } from 'fs';
import { spawnSync } from 'child_process';
import { dirname, join, resolve } from 'path';
import { fileURLToPath, pathToFileURL } from 'url';
const require = createRequire(join(process.env.PLAYWRIGHT_DIR || join(process.env.USERPROFILE || process.env.HOME, 'lemo-opuscar'), 'package.json'));   // playwright-core lives here
const { chromium } = require('playwright-core');

const here = dirname(fileURLToPath(import.meta.url));
const repo = resolve(here, '..', '..');
const [footDir, outFile, flag, stillArg] = process.argv.slice(2);
if (!footDir || !outFile) { console.error('usage: node render.mjs <footageFramesDir> <out.mp4> [--still t1,t2]'); process.exit(1); }
const FPS = 30;

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1080, height: 1920 } });
page.on('console', (m) => console.log('[page]', m.text()));
page.on('requestfailed', (r) => console.error('[missing]', r.url()));
page.on('pageerror', (e) => console.error('[page error]', e.message));
await page.addInitScript((t) => { window.ENV_TXT = t; }, readFileSync(join(repo, 'app/assets/voice/env.txt'), 'utf8'));
const url = pathToFileURL(join(here, 'reels.html')).href + '?foot=' + encodeURIComponent(pathToFileURL(resolve(footDir)).href);
await page.goto(url, { waitUntil: 'networkidle' });
await page.evaluate(() => window.ready);
const TL = await page.evaluate(() => window.TIMELINE);

const shot = async (t, path) => {
  await page.evaluate((tt) => window.seek(tt), t);
  await page.evaluate(() => Promise.all([...document.images].filter((i) => i.src).map((i) => i.decode().catch(() => {}))));
  await page.screenshot({ path, type: 'jpeg', quality: 95 });
};

if (flag === '--still') {
  mkdirSync(dirname(resolve(outFile)), { recursive: true });
  for (const t of stillArg.split(',').map(Number)) await shot(t, resolve(outFile).replace(/\.\w+$/, `-${t}s.jpg`));
  await browser.close(); process.exit(0);
}

const frames = join(dirname(resolve(outFile)), 'frames');
rmSync(frames, { recursive: true, force: true }); mkdirSync(frames, { recursive: true });
const n = TL.duration * FPS;
for (let i = 0; i < n; i++) {
  await shot(i / FPS, join(frames, `f${String(i).padStart(4, '0')}.jpg`));
  if (i % 60 === 0) console.log(`frame ${i}/${n}`);
}
await browser.close();

// Audio: each clip delayed to its time; voice up front, app sounds under it, loudness normalized for Reels.
const clips = [
  ...TL.voice.map((v) => ({ file: join(repo, 'app/assets/voice', v.clip + '.ogg'), at: v.at, vol: 1.0 })),
  ...TL.sfx.map((s) => ({ file: join(repo, 'app/assets/sfx', s.clip + '.ogg'), at: s.at, vol: 0.45 })),
];
const args = ['-y', '-v', 'error', '-framerate', String(FPS), '-i', join(frames, 'f%04d.jpg')];
clips.forEach((c) => args.push('-i', c.file));
const chains = clips.map((c, k) => `[${k + 1}:a]aresample=48000,aformat=channel_layouts=stereo,volume=${c.vol},adelay=${Math.round(c.at * 1000)}:all=1[a${k}]`);
const mix = clips.map((_, k) => `[a${k}]`).join('') + `amix=inputs=${clips.length}:normalize=0,apad,atrim=0:${TL.duration},loudnorm=I=-14:TP=-1.5:LRA=11[aout]`;
args.push('-filter_complex', [...chains, mix].join(';'), '-map', '0:v', '-map', '[aout]',
  '-c:v', 'libx264', '-preset', 'slow', '-crf', '18', '-pix_fmt', 'yuv420p', '-profile:v', 'high', '-movflags', '+faststart',
  '-c:a', 'aac', '-b:a', '192k', '-ar', '48000', '-t', String(TL.duration), resolve(outFile));
const r = spawnSync('ffmpeg', args, { stdio: 'inherit' });
if (r.status !== 0) process.exit(r.status || 1);
console.log('done', resolve(outFile));
