// Local preview of one static .dc.html artboard: node preview.js <file.dc.html> <out.png> [scale]
// Renders the markup inside <x-dc> with the same web fonts, clipped to the artboard's $preview size,
// and prints lint warnings. It does not run the canvas runtime: holes, sc-if and sc-for are not resolved.
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');
(async () => {
  const [, , input, output, scaleArg] = process.argv;
  if (!input || !output) { console.error('usage: node preview.js <file.dc.html> <out.png> [scale]'); process.exit(2); }
  const src = fs.readFileSync(input, 'utf8');
  const warn = [];
  if (!src.includes('<script src="./support.js"></script>')) warn.push('missing the exact <script src="./support.js"></script> line in <head>');
  const m = src.match(/<x-dc>([\s\S]*?)<\/x-dc>/);
  if (!m) { console.error('LINT: no <x-dc>…</x-dc> block'); process.exit(1); }
  let body = m[1];
  let helmet = '';
  body = body.replace(/<helmet>([\s\S]*?)<\/helmet>/, (_, h) => { helmet = h; return ''; });
  if (!/fonts\.googleapis\.com\/css2/.test(helmet)) warn.push('helmet has no Google Fonts css2 link');
  // With the fonts saved in ./fonts (local.css) the page draws offline; otherwise it loads them from Google Fonts.
  if (fs.existsSync(path.join(__dirname, 'fonts', 'local.css'))) helmet = helmet.replace(/<link[^>]*fonts\.googleapis\.com[^>]*>/g, '');
  const pv = src.match(/"\$preview"\s*:\s*\{\s*"width"\s*:\s*(\d+)\s*,\s*"height"\s*:\s*(\d+)\s*\}/);
  if (!pv) warn.push('data-props has no $preview width/height');
  const w = pv ? +pv[1] : 390, h = pv ? +pv[2] : 844;
  if (!/data-dc-script/.test(src)) warn.push('missing <script type="text/x-dc" data-dc-script …> block');
  if (/\{\{/.test(body)) warn.push('found {{holes}} in markup: this preview cannot resolve them; static artboards should have none');
  if (/<sc-if|<sc-for|<dc-import/.test(body)) warn.push('found sc-if / sc-for / dc-import: not rendered by this preview');
  if (/[\u{1F300}-\u{1FAFF}\u{2600}-\u{27BF}\u{FE0F}]/u.test(body)) warn.push('emoji or pictograph character found: use inline stroke SVG icons');
  if (/<img\b/.test(body)) warn.push('<img> found: no external or data images are allowed');
  if (/position:\s*fixed/.test(body)) warn.push('position: fixed found: use absolute inside the root');
  if (/linear-gradient|radial-gradient/.test(body.replace(/repeating-linear-gradient/g, ''))) warn.push('gradient found: no gradient washes');
  if (/border-left:\s*[3-9]px/.test(body)) warn.push('thick left border found: no left-border accent cards');
  if (/FF5A1F/i.test(body) && !/data-mic-open/.test(body)) warn.push('#FF5A1F used without a data-mic-open marker: the Beacon colour is reserved for "microphone is open" elements');
  const local = path.join(__dirname, 'fonts', 'local.css');
  const fontCss = fs.existsSync(local) ? fs.readFileSync(local, 'utf8') : '';
  const html = `<!doctype html><html><head><meta charset="utf-8"><style>${fontCss}</style>${helmet}</head><body style="margin:0">${body}</body></html>`;
  const tmp = output.replace(/\.png$/, '') + '.preview.html';
  fs.writeFileSync(tmp, html);
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: +scaleArg || 1 });
  await page.goto('file://' + path.resolve(tmp));
  await page.evaluate(() => document.fonts.ready);
  await page.waitForTimeout(300);
  // overflow and small-target checks
  const report = await page.evaluate(({ w, h }) => {
    const out = [];
    const root = document.body.firstElementChild;
    if (root) { const r = root.getBoundingClientRect(); if (Math.round(r.width) !== w || Math.round(r.height) !== h) out.push(`root is ${Math.round(r.width)}x${Math.round(r.height)}, expected ${w}x${h}`); }
    if (document.documentElement.scrollHeight > h + 1) out.push(`content is taller than the artboard (${document.documentElement.scrollHeight}px > ${h}px)`);
    if (document.documentElement.scrollWidth > w + 1) out.push(`content is wider than the artboard (${document.documentElement.scrollWidth}px > ${w}px)`);
    for (const el of document.querySelectorAll('button, a[href]')) {
      const r = el.getBoundingClientRect();
      if (r.width && (r.width < 44 || r.height < 44)) out.push(`small touch target ${Math.round(r.width)}x${Math.round(r.height)}: "${(el.getAttribute('aria-label') || el.textContent || '').trim().slice(0, 30)}"`);
      if (!el.textContent.trim() && !el.getAttribute('aria-label')) out.push('icon-only button without aria-label');
    }
    for (const el of document.querySelectorAll('div, span, p, h1, h2, h3, button, a')) {
      if (el.children.length === 0 && el.textContent.trim() && el.scrollWidth > el.clientWidth + 1 && getComputedStyle(el).overflow !== 'visible') out.push(`text clipped: "${el.textContent.trim().slice(0, 40)}"`);
      const r = el.getBoundingClientRect();
      if (el.children.length === 0 && el.textContent.trim() && (r.right > w + 1 || r.bottom > h + 1 || r.left < -1 || r.top < -1)) out.push(`text outside the artboard: "${el.textContent.trim().slice(0, 40)}"`);
    }
    if (document.querySelectorAll('[role="button"], div[onclick], span[onclick]').length) out.push('role="button" or onclick on a div/span: use real <button> or <a href>');
    return out;
  }, { w, h });
  await page.screenshot({ path: output, clip: { x: 0, y: 0, width: w, height: h } });
  await browser.close();
  fs.unlinkSync(tmp);
  const all = warn.concat(report);
  console.log(all.length ? 'LINT:\n- ' + [...new Set(all)].join('\n- ') : 'LINT: clean');
  console.log(`wrote ${output} (${w}x${h})`);
})().catch(e => { console.error(e); process.exit(1); });
