package io.rafael.home;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/** A focusable HUD tile: dark plate, and on focus a target box that snaps in (1.9x, 45 deg, faint -> fit in 0.22 s) plus an optional tag. */
class Tile extends FrameLayout {
    private final Hud.Plate plate = new Hud.Plate();
    private final Paint br = new Paint(Paint.ANTI_ALIAS_FLAG), tagPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float k = 1f;
    private ValueAnimator anim;
    String tag;
    Runnable onFocus, onBlur;

    Tile(Context c) {
        super(c);
        setFocusable(true);
        setClickable(true);
        setWillNotDraw(false);
        setBackground(plate);
        br.setStyle(Paint.Style.STROKE);
        br.setStrokeWidth(Hud.px(3));
        br.setColor(Hud.HOT);
        tagPaint.setTypeface(Hud.mono);
        tagPaint.setTextSize(Hud.px(15));
        tagPaint.setColor(Hud.HOT);
    }

    @Override protected void onFocusChanged(boolean gained, int dir, Rect prev) {
        super.onFocusChanged(gained, dir, prev);
        plate.borderColor = gained ? Hud.HOT : Hud.LINE_SOFT;
        plate.fillColor = gained ? 0x4D1FB3A0 : Hud.PLATE;
        if (gained) {
            if (anim != null) anim.cancel();
            anim = ValueAnimator.ofFloat(0f, 1f).setDuration(220);
            anim.setInterpolator(new DecelerateInterpolator(2f));
            anim.addUpdateListener(a -> { k = (float) a.getAnimatedValue(); invalidate(); });
            anim.start();
            if (onFocus != null) onFocus.run();
        } else if (onBlur != null) onBlur.run();
        invalidate();
    }

    @Override protected void dispatchDraw(Canvas c) {
        super.dispatchDraw(c);
        if (!isFocused()) return;
        float s = 1.9f - 0.9f * k, rot = 45f * (1f - k);
        br.setAlpha((int) (255 * (0.3f + 0.7f * k)));
        int pad = Hud.px(10), len = Hud.px(26);
        float w = getWidth() / 2f + pad, h = getHeight() / 2f + pad;
        c.save();
        c.translate(getWidth() / 2f, getHeight() / 2f);
        c.rotate(rot);
        c.scale(s, s);
        c.drawLine(-w, -h, -w + len, -h, br); c.drawLine(-w, -h, -w, -h + len, br);
        c.drawLine(w, -h, w - len, -h, br);   c.drawLine(w, -h, w, -h + len, br);
        c.drawLine(-w, h, -w + len, h, br);   c.drawLine(-w, h, -w, h - len, br);
        c.drawLine(w, h, w - len, h, br);     c.drawLine(w, h, w, h - len, br);
        c.restore();
        if (tag != null && k > 0.95f) c.drawText(tag, 0, -pad - Hud.px(8), tagPaint);
    }
}
