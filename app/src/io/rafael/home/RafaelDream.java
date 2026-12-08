package io.rafael.home;

import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Screensaver: the voice core at full size with a quiet clock, so home and standby flow into each other. */
public class RafaelDream extends DreamService {
    private final Handler ui = new Handler(Looper.getMainLooper());
    private VoiceCore bg;
    private TextView clock, date;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            Date d = new Date();
            clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(d));
            date.setText(new SimpleDateFormat("EEE · dd MMM yyyy", Locale.US).format(d).toUpperCase(Locale.US));
            ui.postDelayed(this, 10000);
        }
    };

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        Hud.init(this);
        Hud.setScale(getResources().getDisplayMetrics().widthPixels);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF02090B);
        bg = new VoiceCore(this, 960, 500, 1f, null);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(Hud.text(this, Hud.mono, 18, Hud.LINE, "RAFAEL // STANDBY"));
        clock = Hud.text(this, Hud.light, 120, Hud.TEXT, "");
        clock.setLetterSpacing(0.08f);
        box.addView(clock);
        date = Hud.text(this, Hud.mono, 22, Hud.MUTED, "");
        box.addView(date);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        p.leftMargin = Hud.px(110); p.bottomMargin = Hud.px(96);
        root.addView(box, p);
        setContentView(root);
    }

    @Override public void onDreamingStarted() {
        super.onDreamingStarted();
        bg.play(true);
        ui.post(tick);
    }

    @Override public void onDreamingStopped() {
        super.onDreamingStopped();
        ui.removeCallbacks(tick);
        bg.stop();
    }
}
