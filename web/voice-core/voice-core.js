/*
 * Rafael voice core: a pulsating, voice-reactive glyph-ring core. No dependencies.
 *
 *   const core = VoiceCore.mount(document.getElementById('stage'), { palette: 'gold', geometry: 'both' });
 *   core.speak('voice/boot.ogg');      // plays the clip, the core pulses with its loudness
 *   core.listen(true);                 // "listening" pulse, no audio
 *   core.level(0.7);                   // or drive it yourself (0..1) from any audio source; null = automatic
 *   core.destroy();
 *
 * The stage is drawn at 1920x1080 design units and scaled to fit its container (letterboxed).
 * Options: palette 'gold' | 'teal', geometry 'diamond' | 'hexagram' | 'both', motion (default: follows
 * prefers-reduced-motion), centerY (design units, default 520), scale (default 1).
 */
(function (root) {
  'use strict';

  const CSS = `
.vcx{position:absolute;left:50%;top:50%;width:1920px;height:1080px;overflow:hidden;--amp:.15;transform-origin:0 0}
.vcx>*{position:absolute;inset:0}
.vcx svg{width:1920px;height:1080px}
.vcx .o{transform-box:view-box;transform-origin:var(--cx) var(--cy)}
@keyframes vcx-cw{to{transform:rotate(360deg)}}
@keyframes vcx-ccw{to{transform:rotate(-360deg)}}
@keyframes vcx-br{0%,100%{transform:scale(1)}50%{transform:scale(1.025)}}
@keyframes vcx-drift{0%{transform:translate(0,0) rotate(var(--r));opacity:0}12%{opacity:.9}100%{transform:translate(var(--dx),var(--dy)) rotate(calc(var(--r) + 220deg));opacity:0}}
@keyframes vcx-tick{0%{transform:scale(1.35);opacity:0}40%{opacity:1}100%{transform:scale(.92);opacity:0}}
@keyframes vcx-bok{0%,100%{transform:rotate(0deg) scale(1)}50%{transform:rotate(8deg) scale(1.06)}}
.vcx.m .cw1{animation:vcx-cw 240s linear infinite}.vcx.m .cw2{animation:vcx-cw 90s linear infinite}.vcx.m .cw3{animation:vcx-cw 14s linear infinite}
.vcx.m .ccw1{animation:vcx-ccw 160s linear infinite}.vcx.m .ccw2{animation:vcx-ccw 300s linear infinite}.vcx.m .ccw3{animation:vcx-ccw 60s linear infinite}
.vcx.m .br{animation:vcx-br 7s ease-in-out infinite}
.vcx.m .drift{animation:vcx-drift 9s linear infinite;transform-box:fill-box;transform-origin:center}
.vcx .tick{animation:vcx-tick 1.1s cubic-bezier(.33,1,.68,1) infinite}
.vcx.m .bok{animation:vcx-bok 26s ease-in-out infinite;transform-origin:50% 48%}
.vcx .st{stroke-dasharray:30 170;animation:vcx-streak 2s linear infinite}
@keyframes vcx-streak{0%{stroke-dashoffset:200;opacity:0}15%{opacity:1}70%{opacity:1}100%{stroke-dashoffset:0;opacity:0}}
.vcx .st1{animation-duration:2.1s}.vcx .st2{animation-duration:2.9s;animation-delay:-.9s}.vcx .st3{animation-duration:1.7s;animation-delay:-.5s}.vcx .st4{animation-duration:3.5s;animation-delay:-2.2s}
.vcx:not(.m) .st{animation:none}
.vcx .core{transform:scale(calc(.94 + var(--amp) * .2))}
.vcx .rays{opacity:calc(.35 + var(--amp) * .65)}
.vcx .halo{position:absolute;inset:auto;border-radius:50%;width:520px;height:520px;opacity:calc(.55 + var(--amp) * .45);transform:scale(calc(.9 + var(--amp) * .35))}
.vcx .ringlit{opacity:calc(.6 + var(--amp) * .4)}
.vcx .listen{display:none}.vcx.listening .listen{display:block}`;

  const PALETTES = {
    gold: { line: 'hsl(40,100%,60%)', hot: '#FFE9A8', glow: 'rgba(255,190,70,0.85)', band: 'hsla(186,70%,62%,0.55)', coreA: 'rgba(255,236,170,0.95)', coreB: 'rgba(255,150,30,0.45)', glowMid: 'rgba(255,150,40,0.45)', diaFill: 'rgba(60,24,0,0.35)',
      ground: ['#5A2A06', '#2A1003', '#0B0502'], spots: ['40,200,190,.5', '40,170,220,.45', '255,170,60,.5', '40,200,170,.45', '255,210,120,.4', '255,190,90,.4'] },
    teal: { line: 'hsl(172,100%,62%)', hot: '#D9FFF6', glow: 'rgba(90,255,220,0.8)', band: 'hsla(42,100%,62%,0.5)', coreA: 'rgba(225,255,240,0.95)', coreB: 'rgba(60,220,190,0.45)', glowMid: 'rgba(60,200,170,0.4)', diaFill: 'rgba(0,30,30,0.35)',
      ground: ['#0C3A3A', '#06201F', '#02090B'], spots: ['255,180,70,.4', '40,170,220,.45', '40,220,180,.45', '255,190,90,.4', '120,255,220,.35', '40,200,220,.4'] },
  };

  /** Seeded geometry: the invented glyph script, rays, rings and petals. Same recipe as the TV app. */
  function geometry(cx, cy) {
    let seed = 7;
    const rnd = () => { seed = (seed * 9301 + 49297) % 233280; return seed / 233280; };
    const f = (n) => n.toFixed(1);
    const PARTS = [
      [['M', 0, -18], ['L', 0, 14], ['Q', 0, 20, -6, 18]], [['M', 0, -18], ['Q', 6, -21, 9, -14]],
      [['M', 0, -6], ['Q', 10, -6, 9, 2], ['Q', 8, 9, 0, 8]], [['M', 0, -2], ['Q', -10, -2, -9, 6], ['Q', -8, 12, 0, 12]],
      [['M', -7, -2], ['L', 7, -6]], [['M', 0, -14], ['L', 4, -10], ['L', 0, -6], ['L', -4, -10], ['L', 0, -14]],
      [['M', -8, -14], ['Q', -8, -20, 0, -18]], [['M', 2, 12], ['Q', 9, 12, 9, 19]], [['M', -6, 6], ['Q', 0, 2, 6, 6]],
    ];
    const glyphs = [];
    for (let g = 0; g < 26; g++) {
      const parts = [rnd() > 0.3 ? 0 : 1], n = 1 + Math.floor(rnd() * 3);
      for (let k = 0; k < n; k++) { const p = 1 + Math.floor(rnd() * (PARTS.length - 1)); if (!parts.includes(p)) parts.push(p); }
      if (parts[0] === 1) parts.unshift(0);
      glyphs.push(parts.flatMap((i) => PARTS[i]));
    }
    const draw = (gl, map) => gl.map(([c, ...v]) => { const o = []; for (let i = 0; i < v.length; i += 2) { const [x, y] = map(v[i], v[i + 1]); o.push(f(x) + ' ' + f(y)); } return c + o.join(' '); }).join('');
    const ring = (R, s, gap, off) => {
      const n = Math.floor((2 * Math.PI * R) / (22 * s + gap)); let d = '';
      for (let i = 0; i < n; i++) { const th = (i / n) * Math.PI * 2, ux = Math.cos(th), uy = Math.sin(th);
        d += draw(glyphs[(i * 7 + off) % glyphs.length], (x, y) => [cx + (R - y * s) * ux - x * s * uy, cy + (R - y * s) * uy + x * s * ux]); }
      return d;
    };
    const column = (x0, y0, y1, s) => { let d = '', i = 0; for (let y = y0; y <= y1; y += 46 * s) d += draw(glyphs[(i++ * 5 + 3) % glyphs.length], (x, yy) => [x0 + x * s, y + yy * s]); return d; };
    const row = (x0, x1, y0, s) => { let d = '', i = 0; for (let x = x0; x <= x1; x += 24 * s) d += draw(glyphs[(i++ * 3 + 1) % glyphs.length], (xx, y) => [x + xx * s, y0 + y * s]); return d; };
    let raysW = '', raysG = '';
    for (let i = 0; i < 200; i++) {
      const a = (i / 200) * Math.PI * 2 + rnd() * 0.02, r0 = 170 + rnd() * 120, r1 = 620 + rnd() * 1000;
      const seg = 'M' + f(cx + Math.cos(a) * r0) + ' ' + f(cy + Math.sin(a) * r0) + 'L' + f(cx + Math.cos(a) * r1) + ' ' + f(cy + Math.sin(a) * r1);
      if (i % 4 === 0) raysG += seg; else raysW += seg;
    }
    const poly = (n, r, jit, rot) => { let d = ''; for (let i = 0; i < n; i++) { const a = rot + (i / n) * Math.PI * 2, rr = r + (rnd() - 0.5) * jit; d += (i ? 'L' : 'M') + f(cx + Math.cos(a) * rr) + ' ' + f(cy + Math.sin(a) * rr); } return d + 'Z'; };
    let burst = ''; const streaks = ['', '', '', ''];
    for (let i = 0; i < 64; i++) { const a = (i / 64) * Math.PI * 2 + rnd() * 0.05, r0 = 10 + rnd() * 30, r1 = 70 + rnd() * 80; const seg = 'M' + f(cx + Math.cos(a) * r0) + ' ' + f(cy + Math.sin(a) * r0) + 'L' + f(cx + Math.cos(a) * r1) + ' ' + f(cy + Math.sin(a) * r1); burst += seg; streaks[(i * 5 + Math.floor(rnd() * 3)) % 4] += seg; }
    let ticks = '';
    for (let i = 0; i < 72; i++) { const a = (i / 72) * Math.PI * 2, r1 = i % 6 === 0 ? 236 : 218; ticks += 'M' + f(cx + Math.cos(a) * 196) + ' ' + f(cy + Math.sin(a) * 196) + 'L' + f(cx + Math.cos(a) * r1) + ' ' + f(cy + Math.sin(a) * r1); }
    const petals = [];
    for (let i = 0; i < 28; i++) {
      const a = rnd() * Math.PI * 2, d = 200 + rnd() * 260, x = cx + Math.cos(a) * d, y = cy + Math.sin(a) * d * 0.85, l = 8 + rnd() * 14;
      petals.push({ d: 'M' + f(x) + ' ' + f(y) + 'q' + f(l * 0.5) + ' ' + f(-l * 0.35) + ' ' + f(l) + ' 0q' + f(-l * 0.5) + ' ' + f(l * 0.35) + ' ' + f(-l) + ' 0z',
        style: '--dx:' + f(Math.cos(a) * (300 + rnd() * 300)) + 'px;--dy:' + f(Math.sin(a) * (240 + rnd() * 240)) + 'px;--r:' + f(rnd() * 360) + 'deg;animation-delay:-' + f(rnd() * 9) + 's' });
    }
    const dia = (r) => 'M' + cx + ' ' + (cy - r) + 'L' + (cx + r) + ' ' + cy + 'L' + cx + ' ' + (cy + r) + 'L' + (cx - r) + ' ' + cy + 'Z';
    return {
      bandOuter: ring(650, 2.7, 16, 2), ringInner: ring(331, 1.05, 6, 0), ringTiny: ring(470, 0.42, 5, 5),
      strips: column(cx - 321, cy - 128, cy + 132, 0.5) + column(cx + 321, cy - 128, cy + 132, 0.5),
      plates: row(cx - 34, cx + 34, cy - 304, 0.55) + row(cx - 34, cx + 34, cy + 304, 0.55),
      raysW, raysG, burst, streaks, ticks, petals, dia400: dia(400), dia344: dia(344),
      chev: 'M' + (cx - 360) + ' ' + (cy - 90) + 'L' + (cx - 450) + ' ' + cy + 'L' + (cx - 360) + ' ' + (cy + 90) + 'M' + (cx + 360) + ' ' + (cy - 90) + 'L' + (cx + 450) + ' ' + cy + 'L' + (cx + 360) + ' ' + (cy + 90),
      triA: poly(3, 520, 0, -Math.PI / 2) + poly(3, 520, 0, Math.PI / 2), triB: poly(3, 430, 0, 0) + poly(3, 430, 0, Math.PI),
      coreRing: poly(14, 158, 10, 0.1), coreRing2: poly(14, 140, 6, 0.32),
    };
  }

  function markup(P, G, cx, cy, geo) {
    const s = (cls, style, inner) => `<svg viewBox="0 0 1920 1080" aria-hidden="true" class="${cls}" style="${style}">${inner}</svg>`;
    const bok = [[12, 20, 160], [88, 26, 200], [8, 78, 180], [90, 80, 190], [30, 8, 140], [70, 94, 150]]
      .map(([x, y, r], i) => `radial-gradient(circle at ${x}% ${y}%, rgba(${P.spots[i]}) 0, rgba(0,0,0,0) ${r}px)`).join(',');
    const plate = (x, y, w, h) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" fill="rgba(10,4,0,0.55)" stroke="${P.line}" stroke-width="2"/>`;
    return `
<div style="background:radial-gradient(circle at ${cx / 19.2}% ${cy / 10.8}%, ${P.ground[0]} 0%, ${P.ground[1]} 40%, ${P.ground[2]} 75%)"></div>
<div class="bok" style="inset:-80px;background:${bok};filter:blur(18px)"></div>
<div style="background:radial-gradient(circle at ${cx / 19.2}% ${cy / 10.8}%, ${P.glowMid} 0%, rgba(0,0,0,0) 46%)"></div>
${s('', '', `<g class="o ccw2"><path d="${G.bandOuter}" fill="none" stroke="${P.band}" stroke-width="5" stroke-linecap="round" stroke-linejoin="round" opacity=".5"/></g>
  <circle cx="${cx}" cy="${cy}" r="560" fill="none" stroke="${P.line}" stroke-opacity=".35" stroke-width="1.5"/><circle cx="${cx}" cy="${cy}" r="720" fill="none" stroke="${P.line}" stroke-opacity=".25" stroke-width="1.5"/>`)}
${s('rays', `mix-blend-mode:screen;filter:drop-shadow(0 0 6px ${P.glow})`, `<g class="o cw1"><path d="${G.raysW}" stroke="#fff" stroke-opacity=".5" stroke-width="2" fill="none"/></g><g class="o ccw1"><path d="${G.raysG}" stroke="${P.line}" stroke-opacity=".8" stroke-width="3.2" fill="none"/></g>`)}
${s('', `filter:drop-shadow(0 0 4px ${P.glow}) drop-shadow(0 0 16px ${P.glow})`, `
  ${geo !== 'diamond' ? `<g class="o cw2"><path d="${G.triA}" fill="none" stroke="${P.line}" stroke-opacity=".75" stroke-width="3"/></g><g class="o ccw3"><path d="${G.triB}" fill="none" stroke="${P.line}" stroke-opacity=".55" stroke-width="2"/></g>` : ''}
  ${geo !== 'hexagram' ? `<g class="o br"><path d="${G.dia400}" fill="${P.diaFill}" stroke="${P.line}" stroke-width="10"/><path d="${G.dia344}" fill="none" stroke="${P.hot}" stroke-opacity=".7" stroke-width="3"/>
    <path d="${G.chev}" fill="none" stroke="${P.line}" stroke-width="8"/>${plate(cx - 338, cy - 148, 34, 296)}${plate(cx + 304, cy - 148, 34, 296)}${plate(cx - 42, cy - 324, 84, 40)}${plate(cx - 42, cy + 284, 84, 40)}
    <path d="${G.strips}${G.plates}" fill="none" stroke="${P.hot}" stroke-width="1.6" stroke-linecap="round"/></g>` : ''}
  <g class="ringlit"><circle cx="${cx}" cy="${cy}" r="296" fill="none" stroke="${P.line}" stroke-width="2.5"/><circle cx="${cx}" cy="${cy}" r="366" fill="none" stroke="${P.line}" stroke-width="2.5"/>
    <g class="o cw2"><path d="${G.ringInner}" fill="none" stroke="${P.line}" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/></g>
    <g class="o ccw3"><path d="${G.ringTiny}" fill="none" stroke="${P.hot}" stroke-opacity=".7" stroke-width="1.3" stroke-linecap="round"/></g></g>`)}
${s('listen', `filter:drop-shadow(0 0 8px ${P.glow})`, `<g class="o tick"><path d="${G.ticks}" stroke="#fff" stroke-width="4" stroke-linecap="round" fill="none"/></g><g class="o tick" style="animation-delay:-.55s"><path d="${G.ticks}" stroke="${P.line}" stroke-width="3" stroke-linecap="round" fill="none"/></g>`)}
<div class="halo" style="left:${cx - 260}px;top:${cy - 260}px;background:radial-gradient(circle, #fff 0%, ${P.coreA} 20%, ${P.coreB} 42%, rgba(0,0,0,0) 70%)"></div>
${s('core o', `filter:drop-shadow(0 0 10px #fff) drop-shadow(0 0 34px ${P.glow})`, `<g class="o cw3"><path d="${G.burst}" stroke="#fff" stroke-opacity=".22" stroke-width="1.6" fill="none"/>${G.streaks.map((d, i) => `<path class="st st${i + 1}" d="${d}" stroke="#fff" stroke-width="2.6" stroke-linecap="round" fill="none"/>`).join('')}</g>
  <path d="${G.coreRing}" fill="none" stroke="#FFFDF4" stroke-width="16" stroke-linejoin="round"/><path d="${G.coreRing2}" fill="none" stroke="${P.hot}" stroke-opacity=".8" stroke-width="5" stroke-linejoin="round"/>`)}
${s('', '', G.petals.map((p) => `<path class="drift" d="${p.d}" fill="#FFF8EC" fill-opacity=".85" style="${p.style}"/>`).join(''))}
<div style="background:radial-gradient(ellipse 70% 70% at 50% 48%, rgba(0,0,0,0) 55%, rgba(0,0,0,0.55) 100%)"></div>`;
  }

  function mount(container, opts) {
    opts = opts || {};
    if (!document.getElementById('vcx-style')) { const st = document.createElement('style'); st.id = 'vcx-style'; st.textContent = CSS; document.head.appendChild(st); }
    const cx = 960, cy = opts.centerY ?? 520;
    const reduce = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches;
    const el = document.createElement('div');
    el.className = 'vcx' + ((opts.motion ?? !reduce) ? ' m' : '');
    el.style.setProperty('--cx', cx + 'px'); el.style.setProperty('--cy', cy + 'px');
    el.innerHTML = markup(PALETTES[opts.palette] || PALETTES.gold, geometry(cx, cy), cx, cy, opts.geometry || 'both');
    if (getComputedStyle(container).position === 'static') container.style.position = 'relative';
    container.style.overflow = 'hidden';
    container.appendChild(el);

    const fit = () => { const w = container.clientWidth, h = container.clientHeight, s = Math.max(w / 1920, h / 1080) * (opts.scale ?? 1);
      el.style.transform = `translate(-50%,-50%) scale(${s})`; el.style.transformOrigin = '50% 50%'; };
    const ro = new ResizeObserver(fit); ro.observe(container); fit();

    let amp = 0.15, mode = 'idle', manual = null, raf = 0, ctx = null, an = null, buf = null, audio = null, playAt = 0, heard = false;
    const loop = (ms) => {
      const t = ms / 1000;
      let target = 0.15 + 0.1 * Math.sin(t * 1.3);
      if (mode === 'listen') target = 0.4 + 0.22 * Math.sin(t * 4.2) + 0.1 * Math.sin(t * 11);
      if (mode === 'speak') {
        let rms = 0;
        if (an) { an.getByteTimeDomainData(buf); for (let i = 0; i < buf.length; i++) { const v = (buf[i] - 128) / 128; rms += v * v; } rms = Math.sqrt(rms / buf.length); }
        if (rms > 0.01) heard = true;
        target = (!heard && performance.now() - playAt > 400) ? 0.45 + 0.4 * Math.abs(Math.sin(t * 9) * Math.sin(t * 2.3)) : Math.min(1, 0.2 + rms * 4.5);
      }
      if (manual != null) target = Math.min(1, 0.2 + manual * 0.8);
      amp += (target - amp) * (target > amp ? 0.35 : 0.12);
      el.style.setProperty('--amp', amp.toFixed(3));
      raf = requestAnimationFrame(loop);
    };
    raf = requestAnimationFrame(loop);

    const api = {
      element: el,
      /** Play a clip (URL or HTMLAudioElement); resolves when it ends. Must start from a user gesture in browsers. */
      speak(src) {
        if (audio) audio.pause();
        audio = typeof src === 'string' ? new Audio(src) : src;
        mode = 'speak'; heard = false; playAt = performance.now();
        try {
          const A = window.AudioContext || window.webkitAudioContext;
          if (A && !ctx) { ctx = new A(); an = ctx.createAnalyser(); an.fftSize = 512; buf = new Uint8Array(512); an.connect(ctx.destination); }
          if (ctx) { if (ctx.state === 'suspended') ctx.resume(); if (!audio.__vcx) { ctx.createMediaElementSource(audio).connect(an); audio.__vcx = 1; } }
        } catch (e) { an = null; }
        return new Promise((done) => { const end = () => { mode = 'idle'; done(); }; audio.onended = end; audio.onerror = end; audio.play().catch(end); });
      },
      listen(on) { if (audio) audio.pause(); mode = on ? 'listen' : 'idle'; el.classList.toggle('listening', !!on); },
      level(v) { manual = v == null ? null : Math.max(0, Math.min(1, v)); },
      destroy() { cancelAnimationFrame(raf); ro.disconnect(); if (audio) audio.pause(); if (ctx) ctx.close(); el.remove(); },
    };
    return api;
  }

  root.VoiceCore = { mount };
})(typeof window !== 'undefined' ? window : this);
