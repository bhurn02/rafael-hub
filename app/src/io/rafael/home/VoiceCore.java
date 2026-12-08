package io.rafael.home;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * The "Ultimate gold" voice core, drawn live: glyph rings, rays, diamond and hexagram are drawn ONCE into
 * small single-channel bitmaps (ALPHA_8, tinted at draw time) and only rotated per frame, so the 2 GB TV
 * spends a few MB and no video decoder on it. The core pulses with {@link Level}: the voice clip's loudness.
 * Design units are the 1920x1080 mockup's; the core sits at (cx, cy) scaled by s.
 */
final class VoiceCore extends View {
    interface Level { float get(); }   // 0..1 while Rafael speaks, negative when silent

    private static final int GOLD = 0xFFFFB31F, HOT = 0xFFFFE9A8, TEAL = 0xFF52D7E8, WHITE = 0xFFFFFDF4;
    private static final float FRAME_MS = 33f;

    private final float dcx, dcy, ds;
    private final Level level;
    private boolean running;
    private float amp = 0.15f;
    private long t0 = SystemClock.uptimeMillis();

    private float k;            // screen px per design unit (already times ds)
    private float scx, scy;     // core centre on screen
    private Bitmap ground;
    private final List<Layer> layers = new ArrayList<>();
    private Layer rays1, rays2, band, statics, inner, tiny, triA, triB, diamond;

    private final Paint bmp = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint halo, vignette;
    private Path coreRing, coreRing2, leaf;
    private float[] burst, ticks;
    private float[][] petals;   // x, y, dx, dy, rot, delay, len

    VoiceCore(Context c, float cx, float cy, float s, Level level) {
        super(c);
        dcx = cx; dcy = cy; ds = s; this.level = level;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setStrokeCap(Paint.Cap.ROUND);
    }

    // ---------- lifecycle: same calls as the old video background ----------
    void play(boolean motion) { running = motion; invalidate(); }
    void stop() { running = false; }

    private boolean listening;
    private long listenAt;
    /** Listening look: tick marks pulsing inward around the core. */
    void setListening(boolean on) { if (on && !listening) listenAt = SystemClock.uptimeMillis(); listening = on; invalidate(); }

    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); running = false; recycle(); }

    private void recycle() {
        for (Layer l : layers) l.bm.recycle();
        layers.clear();
        if (ground != null) { ground.recycle(); ground = null; }
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        recycle();
        if (w == 0 || h == 0) return;
        float unit = w / 1920f;
        k = unit * ds;
        scx = dcx * unit; scy = dcy * unit;
        build(w, h);
    }

    // ---------- one-time drawing ----------
    private static final class Layer {
        final Bitmap bm; final float res;
        Layer(Bitmap bm, float res) { this.bm = bm; this.res = res; }
    }

    /** A square layer of design radius R around the core, at res times screen resolution. */
    private Layer layer(float R, float res, boolean alphaOnly, Painter p) {
        int size = Math.max(8, Math.round(2 * R * k * res));
        Bitmap bm = Bitmap.createBitmap(size, size, alphaOnly ? Bitmap.Config.ALPHA_8 : Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bm);
        float f = size / (2 * R);
        c.scale(f, f);
        c.translate(R, R);          // design origin = core centre
        p.paint(c);
        Layer l = new Layer(bm, res);
        layers.add(l);
        return l;
    }

    private interface Painter { void paint(Canvas c); }

    private void glowStroke(Canvas c, Path p, int color, float width, float glow) {
        Paint g = new Paint(stroke);
        g.setColor(color); g.setAlpha(Math.round(Color.alpha(color) * 0.55f));
        g.setStrokeWidth(width * 2.2f);
        g.setMaskFilter(new BlurMaskFilter(glow, BlurMaskFilter.Blur.NORMAL));
        c.drawPath(p, g);
        Paint s = new Paint(stroke);
        s.setColor(color); s.setStrokeWidth(width);
        c.drawPath(p, s);
    }

    private void build(int w, int h) {
        Glyphs G = new Glyphs();
        final int A = 0xFFFFFFFF;

        rays1 = layer(1150, 0.5f, true, c -> { glowStroke(c, G.rays(true), 0x80FFFFFF, 2f, 6f); });
        rays2 = layer(1150, 0.5f, true, c -> { glowStroke(c, G.rays(false), 0xCCFFFFFF, 3.2f, 6f); });
        band = layer(730, 0.6f, true, c -> glowStroke(c, G.ring(650, 2.7f, 16, 2), 0x80FFFFFF, 5f, 8f));
        statics = layer(730, 0.6f, true, c -> {
            Paint s = new Paint(stroke); s.setColor(A);
            s.setStrokeWidth(1.5f); s.setAlpha(90); c.drawCircle(0, 0, 560, s);
            s.setAlpha(64); c.drawCircle(0, 0, 720, s);
            Path p = new Path(); p.addCircle(0, 0, 296, Path.Direction.CW); p.addCircle(0, 0, 366, Path.Direction.CW);
            glowStroke(c, p, A, 2.5f, 5f);
        });
        inner = layer(380, 1f, true, c -> glowStroke(c, G.ring(331, 1.05f, 6, 0), A, 2.6f, 5f));
        tiny = layer(490, 0.8f, true, c -> glowStroke(c, G.ring(470, 0.42f, 5, 5), 0xB3FFFFFF, 1.3f, 3f));
        triA = layer(540, 0.6f, true, c -> glowStroke(c, G.tri(520, -90).plus(G.tri(520, 90)), 0xBFFFFFFF, 3f, 6f));
        triB = layer(450, 0.6f, true, c -> glowStroke(c, G.tri(430, 0).plus(G.tri(430, 180)), 0x8CFFFFFF, 2f, 5f));
        diamond = layer(470, 0.7f, false, c -> {
            Path d = diamondPath(400); Path d2 = diamondPath(344);
            Paint f = new Paint(fill); f.setColor(0x593C1800); c.drawPath(d, f);
            glowStroke(c, d, GOLD, 10f, 12f);
            glowStroke(c, d2, 0xB3FFE9A8, 3f, 6f);
            Path chev = new Path();
            chev.moveTo(-360, -90); chev.lineTo(-450, 0); chev.lineTo(-360, 90);
            chev.moveTo(360, -90); chev.lineTo(450, 0); chev.lineTo(360, 90);
            glowStroke(c, chev, GOLD, 8f, 10f);
            Paint plate = new Paint(fill); plate.setColor(0x8C0A0400);
            Paint edge = new Paint(stroke); edge.setColor(GOLD); edge.setStrokeWidth(2);
            for (RectF r : new RectF[]{new RectF(-338, -148, -304, 148), new RectF(304, -148, 338, 148),
                    new RectF(-42, -324, 42, -284), new RectF(-42, 284, 42, 324)}) { c.drawRect(r, plate); c.drawRect(r, edge); }
            Paint gl = new Paint(stroke); gl.setColor(HOT); gl.setStrokeWidth(1.6f);
            c.drawPath(concat(concat(concat(G.column(-321, -128, 132, 0.5f), G.column(321, -128, 132, 0.5f)),
                    G.row(-34, 34, -304, 0.55f)), G.row(-34, 34, 304, 0.55f)), gl);
        });

        // ground: warm centre, teal/amber light spots, blurred once at half size
        ground = Bitmap.createBitmap(Math.max(1, w / 2), Math.max(1, h / 2), Bitmap.Config.RGB_565);
        Canvas g = new Canvas(ground);
        float gs = 0.5f, gx = scx * gs, gy = scy * gs, gr = Math.max(w, h) * gs;
        Paint gp = new Paint();
        gp.setShader(new RadialGradient(gx, gy, gr * 0.75f, new int[]{0xFF5A2A06, 0xFF2A1003, 0xFF0B0502},
                new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP));
        g.drawRect(0, 0, ground.getWidth(), ground.getHeight(), gp);
        float[][] spots = {{.12f, .20f, 160}, {.88f, .26f, 200}, {.08f, .78f, 180}, {.90f, .80f, 190}, {.30f, .08f, 140}, {.70f, .94f, 150}};
        int[] cols = {0x8028C8BE, 0x7328AADC, 0x80FFAA3C, 0x7328C8AA, 0x66FFD278, 0x66FFBE5A};
        for (int i = 0; i < spots.length; i++) {
            Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            float x = spots[i][0] * ground.getWidth(), y = spots[i][1] * ground.getHeight(), r = spots[i][2] * gs * w / 1920f;
            sp.setShader(new RadialGradient(x, y, r, cols[i], 0x00000000, Shader.TileMode.CLAMP));
            g.drawCircle(x, y, r, sp);
        }
        Paint mid = new Paint();
        mid.setShader(new RadialGradient(gx, gy, 600 * k * gs, 0x73FF9628, 0x00FF9628, Shader.TileMode.CLAMP));
        g.drawRect(0, 0, ground.getWidth(), ground.getHeight(), mid);

        halo = new Paint(Paint.ANTI_ALIAS_FLAG);
        halo.setShader(new RadialGradient(0, 0, 260, new int[]{0xFFFFFFFF, 0xF2FFECAA, 0x73FF961E, 0x00000000},
                new float[]{0f, 0.2f, 0.42f, 0.7f}, Shader.TileMode.CLAMP));
        vignette = new Paint();
        vignette.setShader(new RadialGradient(w / 2f, h * 0.48f, Math.max(w, h) * 0.6f, new int[]{0x00000000, 0x00000000, 0x8C000000},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));

        coreRing = G.poly(14, 158, 10, 0.1f);
        coreRing2 = G.poly(14, 140, 6, 0.32f);
        burst = G.burst();
        petals = G.petals();
        leaf = new Path();
        leaf.moveTo(0, 0); leaf.quadTo(0.5f, -0.35f, 1f, 0); leaf.quadTo(0.5f, 0.35f, 0, 0); leaf.close();
    }

    private static Path diamondPath(float r) {
        Path p = new Path();
        p.moveTo(0, -r); p.lineTo(r, 0); p.lineTo(0, r); p.lineTo(-r, 0); p.close();
        return p;
    }

    // ---------- per frame ----------
    @Override protected void onDraw(Canvas c) {
        if (ground == null) return;
        float t = (SystemClock.uptimeMillis() - t0) / 1000f;
        if (!running) t = 0;
        float lv = level == null ? -1 : level.get();
        float target = lv >= 0 ? Math.min(1f, 0.2f + lv * 0.8f) : 0.15f + 0.1f * (float) Math.sin(t * 1.3f);
        amp += (target - amp) * (target > amp ? 0.45f : 0.18f);

        bmp.setShader(null); bmp.setAlpha(255);
        c.drawBitmap(ground, null, new RectF(0, 0, getWidth(), getHeight()), bmp);

        draw(c, band, -1.2f * t, TEAL, 0.55f);
        draw(c, statics, 0, GOLD, 0.6f + amp * 0.4f);
        float rayA = 0.35f + amp * 0.65f;
        draw(c, rays1, 1.5f * t, 0xFFFFFFFF, rayA);
        draw(c, rays2, -2.25f * t, GOLD, rayA);
        draw(c, triA, 4f * t, GOLD, 1f);
        draw(c, triB, -6f * t, GOLD, 1f);
        float breathe = 1f + 0.0125f * (1f - (float) Math.cos(2 * Math.PI * t / 7f));
        drawScaled(c, diamond, 0, breathe, 0xFFFFFFFF, 1f);
        draw(c, inner, 4f * t, GOLD, 0.6f + amp * 0.4f);
        draw(c, tiny, -6f * t, HOT, 0.7f);

        // core
        c.save();
        c.translate(scx, scy);
        c.scale(k, k);
        c.save();
        float hs = 0.9f + amp * 0.35f;
        c.scale(hs, hs);
        halo.setAlpha(Math.round(255 * Math.min(1f, 0.55f + amp * 0.45f)));
        c.drawCircle(0, 0, 260, halo);
        c.restore();
        float cs = 0.94f + amp * 0.2f;
        c.scale(cs, cs);
        c.save();
        c.rotate(25.7f * t);
        stroke.setColor(0x38FFFFFF); stroke.setStrokeWidth(1.6f); c.drawLines(burst, stroke);
        streaks(t);
        stroke.setColor(GOLD); stroke.setAlpha(110); stroke.setStrokeWidth(7f); c.drawLines(streak, 0, streakN, stroke);
        stroke.setColor(0xFFFFFFFF); stroke.setStrokeWidth(2.6f); c.drawLines(streak, 0, streakN, stroke);
        c.restore();
        stroke.setColor(GOLD); stroke.setAlpha(110); stroke.setStrokeWidth(40f); c.drawPath(coreRing, stroke);
        stroke.setColor(WHITE); stroke.setStrokeWidth(16f); c.drawPath(coreRing, stroke);
        stroke.setColor(0xCCFFE9A8); stroke.setStrokeWidth(5f); c.drawPath(coreRing2, stroke);
        c.restore();

        // petals drifting outward
        fill.setColor(0xFFFFF8EC);
        for (float[] p : petals) {
            float q = ((t + p[5]) % 9f) / 9f;
            float a = q < 0.12f ? q / 0.12f * 0.9f : 0.9f * (1f - (q - 0.12f) / 0.88f);
            if (!running) a = 0.5f;
            fill.setAlpha(Math.round(255 * 0.85f * a));
            c.save();
            c.translate(scx + (p[0] + p[2] * q) * k, scy + (p[1] + p[3] * q) * k);
            c.rotate(p[4] + 220f * q);
            c.scale(p[6] * k, p[6] * k);
            c.drawPath(leaf, fill);
            c.restore();
        }
        if (listening) {
            if (ticks == null) {
                ticks = new float[72 * 4];
                for (int i = 0; i < 72; i++) { double a = i * 2 * Math.PI / 72; float r1 = i % 6 == 0 ? 236 : 218;
                    ticks[i * 4] = (float) Math.cos(a) * 196; ticks[i * 4 + 1] = (float) Math.sin(a) * 196;
                    ticks[i * 4 + 2] = (float) Math.cos(a) * r1; ticks[i * 4 + 3] = (float) Math.sin(a) * r1; }
            }
            float lt = (SystemClock.uptimeMillis() - listenAt) / 1000f;
            for (int k2 = 0; k2 < 2; k2++) {
                float q = ((lt + k2 * 0.55f) % 1.1f) / 1.1f;
                float sc = 1.35f - 0.43f * (1f - (1f - q) * (1f - q) * (1f - q));
                float al = q < 0.4f ? q / 0.4f : 1f - (q - 0.4f) / 0.6f;
                c.save(); c.translate(scx, scy); c.scale(k * sc, k * sc);
                stroke.setColor(k2 == 0 ? 0xFFFFFFFF : GOLD); stroke.setAlpha(Math.round(255 * al)); stroke.setStrokeWidth(k2 == 0 ? 4f : 3f);
                c.drawLines(ticks, stroke);
                c.restore();
            }
            if (!running) postInvalidateDelayed((long) FRAME_MS);
        }
        c.drawRect(0, 0, getWidth(), getHeight(), vignette);

        if (running) postInvalidateDelayed((long) FRAME_MS);
    }

    private static final float[] SPEED = {1 / 2.1f, 1 / 2.9f, 1 / 1.7f, 1 / 3.5f}, PHASE = {0f, 0.31f, 0.29f, 0.63f};
    private final float[] streak = new float[64 * 4];
    private int streakN;

    /** Each line carries a short light streak shooting outward; four groups at different speeds, so they alternate. */
    private void streaks(float t) {
        streakN = 0;
        for (int i = 0; i < 64; i++) {
            int g = (i * 5 + (i * 7 % 3)) % 4;
            float q = (t * SPEED[g] + PHASE[g]) % 1f;
            if (!running) q = 0.45f;
            float x0 = burst[i * 4], y0 = burst[i * 4 + 1], x1 = burst[i * 4 + 2], y1 = burst[i * 4 + 3];
            float len = (float) Math.hypot(x1 - x0, y1 - y0);
            float a = q * 200f - 30f, b = a + 30f;              // the dash, in design units along the line
            a = Math.max(0f, a); b = Math.min(len, b);
            if (b <= a) continue;
            float ux = (x1 - x0) / len, uy = (y1 - y0) / len;
            streak[streakN++] = x0 + ux * a; streak[streakN++] = y0 + uy * a;
            streak[streakN++] = x0 + ux * b; streak[streakN++] = y0 + uy * b;
        }
    }

    private void draw(Canvas c, Layer l, float deg, int color, float alpha) { drawScaled(c, l, deg, 1f, color, alpha); }

    private void drawScaled(Canvas c, Layer l, float deg, float s, int color, float alpha) {
        c.save();
        c.translate(scx, scy);
        c.rotate(deg % 360f);
        float f = s / l.res;
        c.scale(f, f);
        bmp.setColor(color);
        bmp.setAlpha(Math.round(Color.alpha(color) * Math.max(0f, Math.min(1f, alpha))));
        c.drawBitmap(l.bm, -l.bm.getWidth() / 2f, -l.bm.getHeight() / 2f, bmp);
        c.restore();
    }

    // ---------- the invented glyph script and the geometry, same recipe as the mockup ----------
    private static final class Glyphs {
        private long seed = 7;
        private final float[][][] glyphs = new float[26][][];   // segments: {cmd, x, y, (x2, y2)}

        private float rnd() { seed = (seed * 9301 + 49297) % 233280; return seed / 233280f; }

        private static final float[][][] PARTS = {
            {{'M', 0, -18}, {'L', 0, 14}, {'Q', 0, 20, -6, 18}},
            {{'M', 0, -18}, {'Q', 6, -21, 9, -14}},
            {{'M', 0, -6}, {'Q', 10, -6, 9, 2}, {'Q', 8, 9, 0, 8}},
            {{'M', 0, -2}, {'Q', -10, -2, -9, 6}, {'Q', -8, 12, 0, 12}},
            {{'M', -7, -2}, {'L', 7, -6}},
            {{'M', 0, -14}, {'L', 4, -10}, {'L', 0, -6}, {'L', -4, -10}, {'L', 0, -14}},
            {{'M', -8, -14}, {'Q', -8, -20, 0, -18}},
            {{'M', 2, 12}, {'Q', 9, 12, 9, 19}},
            {{'M', -6, 6}, {'Q', 0, 2, 6, 6}},
        };

        Glyphs() {
            for (int g = 0; g < glyphs.length; g++) {
                List<Integer> parts = new ArrayList<>();
                parts.add(rnd() > 0.3f ? 0 : 1);
                int n = 1 + (int) (rnd() * 3);
                for (int i = 0; i < n; i++) { int p = 1 + (int) (rnd() * (PARTS.length - 1)); if (!parts.contains(p)) parts.add(p); }
                if (parts.get(0) == 1) parts.add(0, 0);
                List<float[]> segs = new ArrayList<>();
                for (int p : parts) for (float[] s : PARTS[p]) segs.add(s);
                glyphs[g] = segs.toArray(new float[0][]);
            }
        }

        private interface Map { float[] at(float x, float y); }

        private void glyph(Path out, float[][] gl, Map m) {
            for (float[] s : gl) {
                float[] a = m.at(s[1], s[2]);
                if (s[0] == 'M') out.moveTo(a[0], a[1]);
                else if (s[0] == 'L') out.lineTo(a[0], a[1]);
                else { float[] b = m.at(s[3], s[4]); out.quadTo(a[0], a[1], b[0], b[1]); }
            }
        }

        /** A ring of glyphs at radius R, tops facing outward. */
        Path ring(float R, float s, float gap, int off) {
            Path p = new Path();
            int n = (int) Math.floor(2 * Math.PI * R / (22 * s + gap));
            for (int i = 0; i < n; i++) {
                double th = i * 2 * Math.PI / n;
                final float ux = (float) Math.cos(th), uy = (float) Math.sin(th);
                glyph(p, glyphs[(i * 7 + off) % glyphs.length], (x, y) -> new float[]{(R - y * s) * ux - x * s * uy, (R - y * s) * uy + x * s * ux});
            }
            return p;
        }

        Path column(float x0, float y0, float y1, float s) {
            Path p = new Path(); int i = 0;
            for (float y = y0; y <= y1; y += 46 * s) { final float yy = y; glyph(p, glyphs[(i++ * 5 + 3) % glyphs.length], (x, gy) -> new float[]{x0 + x * s, yy + gy * s}); }
            return p;
        }

        Path row(float x0, float x1, float y0, float s) {
            Path p = new Path(); int i = 0;
            for (float x = x0; x <= x1; x += 24 * s) { final float xx = x; glyph(p, glyphs[(i++ * 3 + 1) % glyphs.length], (gx, y) -> new float[]{xx + gx * s, y0 + y * s}); }
            return p;
        }

        Path rays(boolean white) {
            Path w = new Path(), g = new Path();
            long keep = seed; seed = 41;
            for (int i = 0; i < 200; i++) {
                double a = i * 2 * Math.PI / 200 + rnd() * 0.02; float r0 = 170 + rnd() * 120, r1 = 620 + rnd() * 480;
                Path p = i % 4 == 0 ? g : w;
                p.moveTo((float) Math.cos(a) * r0, (float) Math.sin(a) * r0);
                p.lineTo((float) Math.cos(a) * r1, (float) Math.sin(a) * r1);
            }
            seed = keep;
            return white ? w : g;
        }

        Poly tri(float r, float rotDeg) { return new Poly(poly(3, r, 0, (float) Math.toRadians(rotDeg))); }

        Path poly(int n, float r, float jit, float rot) {
            Path p = new Path();
            for (int i = 0; i < n; i++) {
                double a = rot + i * 2 * Math.PI / n; float rr = r + (rnd() - 0.5f) * jit;
                float x = (float) Math.cos(a) * rr, y = (float) Math.sin(a) * rr;
                if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
            }
            p.close();
            return p;
        }

        float[] burst() {
            float[] l = new float[64 * 4];
            for (int i = 0; i < 64; i++) {
                double a = i * 2 * Math.PI / 64 + rnd() * 0.05; float r0 = 10 + rnd() * 30, r1 = 70 + rnd() * 80;
                l[i * 4] = (float) Math.cos(a) * r0; l[i * 4 + 1] = (float) Math.sin(a) * r0;
                l[i * 4 + 2] = (float) Math.cos(a) * r1; l[i * 4 + 3] = (float) Math.sin(a) * r1;
            }
            return l;
        }

        float[][] petals() {
            float[][] out = new float[28][];
            for (int i = 0; i < out.length; i++) {
                double a = rnd() * 2 * Math.PI; float d = 200 + rnd() * 260;
                out[i] = new float[]{(float) Math.cos(a) * d, (float) Math.sin(a) * d * 0.85f,
                        (float) Math.cos(a) * (300 + rnd() * 300), (float) Math.sin(a) * (240 + rnd() * 240),
                        rnd() * 360, rnd() * 9, 8 + rnd() * 14};
            }
            return out;
        }
    }

    /** A path that can absorb others, so several glyph runs share one stroke. */
    private static final class Poly extends Path {
        Poly(Path p) { super(p); }
        Poly plus(Path o) { addPath(o); return this; }
    }

    private static Path concat(Path a, Path b) { a.addPath(b); return a; }
}
