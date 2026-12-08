package io.rafael.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

/** Shared look: colours, fonts, scale (design grid is 1920x1080) and the dark HUD plate. */
final class Hud {
    static final int LINE = 0xFF3DFFE5;      // hsl(172,100%,62%)
    static final int LINE_SOFT = 0x473DFFE5; // 28 %
    static final int HOT = 0xFFDCF9F5;       // hsl(172,70%,92%)
    static final int GOLD = 0xFFFFC53D;      // hsl(42,100%,62%)
    static final int TEXT = 0xFFE6FBFF;
    static final int MUTED = 0xFF9FC9D3;
    static final int DIM = 0xFF7FA9B3;
    static final int PLATE = 0xC7010810;

    static Typeface light, medium, semibold, mono;
    static float scale = 1f;

    static void init(Context c) {
        if (mono != null) return;
        light = Typeface.createFromAsset(c.getAssets(), "fonts/Rajdhani-Light.ttf");
        medium = Typeface.createFromAsset(c.getAssets(), "fonts/Rajdhani-Medium.ttf");
        semibold = Typeface.createFromAsset(c.getAssets(), "fonts/Rajdhani-SemiBold.ttf");
        mono = Typeface.createFromAsset(c.getAssets(), "fonts/ShareTechMono-Regular.ttf");
    }

    static void setScale(int screenWidth) { scale = screenWidth / 1920f; }

    static int px(float v) { return Math.round(v * scale); }

    static TextView text(Context c, Typeface tf, float size, int color, String s) {
        TextView t = new TextView(c);
        t.setTypeface(tf);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * scale);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setText(s);
        return t;
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("rafael", Context.MODE_PRIVATE); }

    /** Translucent near-black plate, 1 px border, corner ticks. */
    static final class Plate extends Drawable {
        private final Paint fill = new Paint(), border = new Paint(), tick = new Paint();
        int borderColor = LINE_SOFT, tickColor = LINE, fillColor = PLATE;

        Plate() {
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(Math.max(1, px(1.5f)));
            tick.setStyle(Paint.Style.STROKE);
            tick.setStrokeWidth(Math.max(2, px(2.5f)));
        }

        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            fill.setColor(fillColor);
            border.setColor(borderColor);
            tick.setColor(tickColor);
            c.drawRect(b, fill);
            c.drawRect(b.left, b.top, b.right - 1, b.bottom - 1, border);
            int k = px(10);
            c.drawLine(b.left, b.top, b.left + k, b.top, tick);
            c.drawLine(b.left, b.top, b.left, b.top + k, tick);
            c.drawLine(b.right, b.bottom, b.right - k, b.bottom, tick);
            c.drawLine(b.right, b.bottom, b.right, b.bottom - k, tick);
        }

        @Override public void setAlpha(int a) { }
        @Override public void setColorFilter(ColorFilter f) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    static View plate(View v) { v.setBackground(new Plate()); return v; }

    private Hud() { }
}
