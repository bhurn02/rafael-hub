package io.rafael.home;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String[][] PINNED = {
            {"com.stremio.one", "Stremio", "DEBRID", "stremio"},
            {"com.nuvio.tv", "Nuvio", "DEBRID", "nuvio"},
            {"com.google.android.youtube.tv", "YouTube", "VIDEO", "youtube"},
            {"com.bstar.intl.tv", "Bilibili", "ANIME", "bilibili"},
    };
    private static final long COOLDOWN = 10 * 60 * 1000L;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private FrameLayout root, overlay;
    private VoiceCore bg;
    private Audio audio;
    private TextView title, clock, status, subTag, subText;
    private TextView[] chipValues = new TextView[4];
    private TextView linkUnit;
    private LinearLayout logList;   // RAFAEL // LOG: the last few lines Rafael said or heard
    private LinearLayout recentRow, appRow, sub, favRow, watchRow;
    private FrameLayout page;            // everything that slides up when you go down to Recent / Continue watching
    private float pageY;
    private TextView watchSub;
    private boolean allAppsOpen;
    private Runnable overlayBack;        // Back inside an overlay goes here first (options -> All apps, link -> settings)
    private volatile int linkSession;
    private long watchAt;
    private AdbSelf adb;
    private final java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(2);
    private final View[] bars = new View[4];
    private boolean resumed, netLost, stopped, okHeld, assistantOver;
    private Listen listen;
    private String focusKey;          // the tile you were on, restored after settings, overlays and apps
    private String lastFav;           // the favorite last focused, so EDIT opens All apps on it
    private boolean quietFocus;
    private TextView hint;
    private static final String HINT = "Hold OK to talk to Rafael.", HINT_ON = "Listening… press Back to cancel.";
    private ConnectivityManager.NetworkCallback netCb;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        Hud.init(this);
        Hud.setScale(getResources().getDisplayMetrics().widthPixels);
        Watch.init(this);
        adb = new AdbSelf(this);
        audio = new Audio(this);
        audio.onVoiceStart = () -> ui.post(() -> setBars(true));
        audio.onVoiceEnd = () -> ui.post(() -> { setBars(false); ui.postDelayed(this::hideSub, 700); });
        listen = new Listen(this, new Listen.Callback() {
            @Override public void onListening() { showSub("Listening", "Speak now…", false); }
            @Override public void onPartial(String t) { subText.setText(t); }
            @Override public void onHeard(String t) { bg.setListening(false); hint.setText(HINT); addLog("Heard", t, false); command(t); }
            @Override public void onFailed(String why) { bg.setListening(false); hint.setText(HINT); notice("Notice", why, why.contains("not available") ? "no_speech" : why.contains("ermission") ? "mic" : "not_heard", "notice"); }
        });
        build();
        handleAction(getIntent());
    }

    // ---------- Rafael listening (home screen only) ----------
    private void startListening() {
        if (!Listen.available(this)) { notice("Notice", "Speech recognition is not available on this TV.", "no_speech", "notice"); return; }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 7); return;
        }
        audio.stopVoice();
        audio.sfx("notice");
        bg.setListening(true);
        hint.setText(HINT_ON);
        showSub("Listening", "Speak now…", false);
        listen.start();
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (code == 7 && r.length > 0 && r[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) startListening();
        else if (code == 7) notice("Notice", "Rafael needs the microphone to listen.", "mic", "notice");
    }

    /** What Rafael does with a sentence: open an app, report, or hand it to search. */
    private void command(String said) {
        String s = said.toLowerCase(java.util.Locale.US);
        boolean search = s.startsWith("search") || s.startsWith("find") || s.contains(" search ");
        if (search) {
            String q = s.replaceAll("\\b(search|find|for|on|in|youtube)\\b", " ").replaceAll("\\s+", " ").trim();
            if (q.isEmpty()) q = said;
            if (s.contains("youtube")) {
                speak("Answer", "Searching YouTube for \u201c" + q + "\u201d.", "search_yt");
                Intent i = new Intent(Intent.ACTION_SEARCH).setPackage("com.google.android.youtube.tv").putExtra(android.app.SearchManager.QUERY, q);
                ui.postDelayed(() -> start(i), 500); return;
            }
            webSearch(q); return;
        }
        if (s.matches("(?s).*\\b(take over|takeover)\\b.*")) { takeOver(); return; }   // "Rafael, take over": analyse, then clean up
        if (s.matches("(?s).*\\b(analy[sz]\\w*|scan)\\b.*")) { analysis(); return; }    // report only
        for (String[] a : PINNED) {
            if (s.contains(a[1].toLowerCase(java.util.Locale.US))) {
                Intent i = getPackageManager().getLeanbackLaunchIntentForPackage(a[0]);
                if (i == null) i = getPackageManager().getLaunchIntentForPackage(a[0]);
                if (i == null) { notice("Notice", a[1] + " is not installed.", "notinstalled", "notice"); return; }
                audio.sfx("lock");
                showSub("Answer", "Launching " + a[1] + ".", false);
                audio.say(a[3]);
                Intent go = i; ui.postDelayed(() -> start(go), 1300); return;
            }
        }
        if (s.contains("live tv") || s.equals("tv")) { speak("Answer", "Switching to live TV.", "livetv"); launch("com.mediatek.wwtv.tvcenter", null); return; }
        if (s.contains("clean") || s.contains("optimi") || s.contains("boost")) { cleanUp(); return; }
        if (s.contains("setting")) { openSettings(); return; }
        if (s.contains("memory") || s.matches("(?s).*\\bram\\b.*") || s.contains("status") || s.contains("storage")) {
            android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
            ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
            long free = new java.io.File("/data").getUsableSpace();
            notice("Report", "Available memory is " + (mi.availMem >> 20) + " MB. Storage free: " + String.format(java.util.Locale.US, "%.1f", free / 1073741824.0) + " GB.", "report", "notice");
            return;
        }
        webSearch(said);
    }

    /** "Rafael, take over": the spoken acknowledgement, then a real clean up once the line has played. */
    private void takeOver() {
        notice("Answer", "Affirmative. Initiating home screen analysis.", "analysis", "lock");
        ui.postDelayed(this::cleanUp, 3200);
    }

    /** "Run an analysis" or "scan": a spoken acknowledgement, then a live report. Changes nothing. */
    private void analysis() {
        notice("Answer", "Affirmative. Initiating home screen analysis.", "analysis", "lock");
        ui.postDelayed(() -> {
            long mem = memFreeMb(), sto = storageFreeMb();   // the numbers are on the left; the log gets the verdict
            String verdict = mem < 200 ? "Memory is low. Say clean up to reclaim it." : sto < 300 ? "Storage is almost full." : "Analysis complete. System nominal.";
            notice("Report", verdict, "report", mem < 200 || sto < 300 ? "warn" : "notice");
        }, 4200);
    }

    private void openSettings() {
        speak("Answer", "Opening system settings.", "settings");
        ui.postDelayed(() -> start(new Intent(Settings.ACTION_SETTINGS)), 380);
    }

    private void webSearch(String q) {
        speak("Answer", "Searching for \u201c" + q + "\u201d.", "search");
        Intent i = new Intent(Intent.ACTION_WEB_SEARCH).putExtra(android.app.SearchManager.QUERY, q);
        ui.postDelayed(() -> start(i), 500);
    }

    /** Hold OK anywhere on the home screen to talk to Rafael; a short press still opens the focused tile. */
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        if (listen.active() && e.getAction() == KeyEvent.ACTION_DOWN && code == KeyEvent.KEYCODE_BACK) {
            listen.stop(); bg.setListening(false); hint.setText(HINT); hideSub(); return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() >= 1 && !okHeld) {
                if (overlay == null) { okHeld = true; startListening(); return true; }
                String pk = allAppsOpen ? pkgOf(getCurrentFocus()) : null;
                if (pk != null) { okHeld = true; showAppOptions(pk, true); return true; }
            }
            if (okHeld) { if (e.getAction() == KeyEvent.ACTION_UP) okHeld = false; return true; }
        }
        return super.dispatchKeyEvent(e);
    }

    /** Google Assistant (the remote's mic button) opens as a panel over us: show Rafael listening behind it. */
    @Override public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (has) { if (assistantOver) { assistantOver = false; bg.setListening(false); } return; }
        ui.postDelayed(() -> { if (!stopped && !hasWindowFocus() && !listen.active()) { assistantOver = true; bg.setListening(true); bg.play(Audio.on(this, Audio.MOTION)); } }, 450);
    }

    @Override protected void onStart() { super.onStart(); stopped = false; }

    @Override protected void onStop() {
        super.onStop(); stopped = true;
        assistantOver = false; bg.setListening(false); bg.stop();
        if (listen.active()) listen.stop();
        if (hint != null) hint.setText(HINT);
    }

    // ---------- layout ----------
    private FrameLayout.LayoutParams at(int x, int y, int w, int h) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(w < 0 ? w : Hud.px(w), h < 0 ? h : Hud.px(h));
        p.leftMargin = Hud.px(x); p.topMargin = Hud.px(y);
        return p;
    }

    private void build() {
        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF02090B);
        root.setClipChildren(false);
        bg = new VoiceCore(this, 960, 360, 0.7f, () -> {
            if (listen != null && listen.active()) return listen.level();
            if (assistantOver) { double t = SystemClock.uptimeMillis() / 1000.0; return (float) (0.3 + 0.22 * Math.sin(t * 4.2) + 0.1 * Math.sin(t * 11)); }
            return audio == null ? -1f : audio.level();
        });
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));
        page = new FrameLayout(this);
        page.setClipChildren(false);
        root.addView(page, new FrameLayout.LayoutParams(-1, Hud.px(1810)));

        title = Hud.text(this, Hud.light, 64, Hud.TEXT, "RAFAEL");
        title.setLetterSpacing(0.4f);
        page.addView(title, at(110, 66, -2, -2));
        page.addView(Hud.text(this, Hud.mono, 20, Hud.LINE, "// HOME SCAN · HISENSE A4"), at(112, 140, -2, -2));


        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);
        clock = Hud.text(this, Hud.mono, 52, Hud.TEXT, "");
        status = Hud.text(this, Hud.mono, 20, Hud.LINE, "SYSTEM NOMINAL");
        right.addView(clock); right.addView(status);
        FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.TOP);
        rp.rightMargin = Hud.px(110); rp.topMargin = Hud.px(66);
        page.addView(right, rp);

        String[][] chips = {{"MEMORY FREE", "MB"}, {"STORAGE FREE", "GB"}, {"LINK", ""}, {"SYSTEM", "ARMV7"}};
        for (int i = 0; i < 4; i++) {
            LinearLayout c = new LinearLayout(this);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER_VERTICAL);
            c.setPadding(Hud.px(18), 0, Hud.px(18), 0);
            Hud.plate(c);
            c.addView(Hud.text(this, Hud.semibold, 17, Hud.MUTED, chips[i][0]));
            LinearLayout v = new LinearLayout(this);
            v.setGravity(Gravity.BOTTOM);
            chipValues[i] = Hud.text(this, Hud.mono, 28, Hud.GOLD, "");
            v.addView(chipValues[i]);
            TextView unit = Hud.text(this, Hud.mono, 18, Hud.MUTED, chips[i][1].isEmpty() ? "" : " " + chips[i][1]);
            if (i == 2) linkUnit = unit;
            v.addView(unit);
            c.addView(v);
            page.addView(c, at(110, 190 + i * 78, 250, 68));
        }

        LinearLayout log = new LinearLayout(this);
        log.setOrientation(LinearLayout.VERTICAL);
        log.setPadding(Hud.px(24), Hud.px(20), Hud.px(24), Hud.px(20));
        Hud.plate(log);
        log.addView(Hud.text(this, Hud.mono, 15, Hud.LINE, "RAFAEL // LOG"));
        logList = new LinearLayout(this);
        logList.setOrientation(LinearLayout.VERTICAL);
        log.addView(logList);
        hint = Hud.text(this, Hud.medium, 18, Hud.GOLD, HINT);
        hint.setPadding(0, Hud.px(14), 0, 0);
        log.addView(hint);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Hud.px(300), -2, Gravity.END | Gravity.TOP);
        lp.rightMargin = Hud.px(110); lp.topMargin = Hud.px(190);
        page.addView(log, lp);

        TextView favLabel = Hud.text(this, Hud.semibold, 18, Hud.MUTED, "FAVORITES   \u00b7   EDIT FOR OPTIONS");
        favLabel.setLetterSpacing(0.15f);
        favLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        page.addView(favLabel, at(0, 652, 1920, -2));
        favRow = new LinearLayout(this);
        favRow.setGravity(Gravity.CENTER_HORIZONTAL);
        favRow.setClipChildren(false);
        page.addView(favRow, at(0, 688, 1920, 160));

        appRow = new LinearLayout(this);
        appRow.setClipChildren(false);
        page.addView(appRow, at(420, 880, 1096, 60));

        TextView peek = Hud.text(this, Hud.mono, 15, Hud.DIM, "DOWN FOR RECENT  \u00b7  CONTINUE WATCHING");
        peek.setLetterSpacing(0.2f);
        peek.setGravity(Gravity.CENTER_HORIZONTAL);
        page.addView(peek, at(0, 984, 1920, -2));

        page.addView(Hud.text(this, Hud.semibold, 22, Hud.TEXT, "RECENT"), at(110, 1090, -2, -2));
        recentRow = new LinearLayout(this);
        recentRow.setClipChildren(false);
        page.addView(recentRow, at(110, 1130, 1700, 160));

        page.addView(Hud.text(this, Hud.semibold, 22, Hud.TEXT, "CONTINUE WATCHING"), at(110, 1326, -2, -2));
        watchSub = Hud.text(this, Hud.mono, 15, Hud.DIM, "");
        watchSub.setLetterSpacing(0.15f);
        page.addView(watchSub, at(400, 1333, -2, -2));
        watchRow = new LinearLayout(this);
        watchRow.setClipChildren(false);
        page.addView(watchRow, at(110, 1370, 1700, 320));

        sub = new LinearLayout(this);
        sub.setGravity(Gravity.CENTER_VERTICAL);
        sub.setPadding(Hud.px(28), Hud.px(12), Hud.px(28), Hud.px(12));
        Hud.plate(sub);
        LinearLayout barBox = new LinearLayout(this);
        barBox.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < 4; i++) {
            bars[i] = new View(this);
            bars[i].setBackgroundColor(Hud.LINE);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(Hud.px(4), Hud.px(34));
            bp.rightMargin = Hud.px(4);
            barBox.addView(bars[i], bp);
        }
        sub.addView(barBox);
        subTag = Hud.text(this, Hud.semibold, 24, Hud.LINE, "");
        subTag.setPadding(Hud.px(18), 0, Hud.px(18), 0);
        sub.addView(subTag);
        subText = Hud.text(this, Hud.medium, 28, 0xFFF2FCFF, "");
        sub.addView(subText);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        sp.bottomMargin = Hud.px(48);
        sub.setVisibility(View.GONE);
        root.addView(sub, sp);

        setContentView(root);
        buildAppRow();
        buildFavorites();
    }

    private Tile appTile(String name, String code, float weight, Runnable open) {
        Tile t = new Tile(this);
        t.setPadding(Hud.px(18), 0, Hud.px(18), 0);
        LinearLayout in = new LinearLayout(this);
        in.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = Hud.text(this, Hud.semibold, weight > 1.2f ? 25 : 21, Hud.TEXT, name);
        n.setLetterSpacing(weight > 1.2f ? 0.05f : 0.04f);
        n.setSingleLine(true);
        in.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        in.addView(Hud.text(this, Hud.mono, 13, Hud.DIM, code));
        t.addView(in, new FrameLayout.LayoutParams(-1, -1));
        t.setOnClickListener(v -> open.run());
        t.setTag("app:" + name);
        t.onFocus = () -> { setPage(0); if (!quietFocus) { audio.sfx("move"); audio.sayName("app_" + name.toLowerCase(Locale.US).replace(' ', '_')); } focusKey = "app:" + name; };
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, weight);
        p.rightMargin = Hud.px(16);
        appRow.addView(t, p);
        return t;
    }

    private void buildAppRow() {
        appRow.removeAllViews();
        appTile("All apps", "ALL", 1f, () -> { voice("allapps"); showAllApps(null); });
        appTile("Inputs", "SRC", 1f, () -> { voice("inputs"); showInputs(); });
        appTile("Clean up", "BOOST", 1f, this::cleanUp);
        appTile("Settings", "SYS", 1f, this::openSettings);
        appTile("Rafael", "CFG", 1f, () -> { voice("config"); showConfig(); });
    }

    private void buildRecent() {
        recentRow.removeAllViews();
        List<String> pk = recentPackages();
        for (int i = 0; i < pk.size() && i < 7; i++) bannerTile(pk.get(i), "rec", 200, -510, recentRow);
    }

    // ---------- favorites (picked by you; Menu or hold OK in All apps to add, remove, move) ----------
    private List<String> favorites() {
        String s = Hud.prefs(this).getString("favorites", null);
        List<String> out = new ArrayList<>();
        if (s == null) for (String[] a : PINNED) out.add(a[0]);
        else for (String p : s.split(",")) if (!p.isEmpty()) out.add(p);
        PackageManager pm = getPackageManager();
        List<String> ok = new ArrayList<>();
        for (String p : out) if (pm.getLeanbackLaunchIntentForPackage(p) != null || pm.getLaunchIntentForPackage(p) != null) ok.add(p);
        return ok;
    }

    private void saveFavorites(List<String> f) { Hud.prefs(this).edit().putString("favorites", android.text.TextUtils.join(",", f)).apply(); }

    private void buildFavorites() {
        favRow.removeAllViews();
        List<String> f = favorites();
        Tile firstFav = null;
        for (String p : f) { Tile t = bannerTile(p, "fav", 200, 0, favRow); if (firstFav == null) firstFav = t; }
        // Always last in the row: All apps, where holding OK opens app options. Some TVs (Hisense A4) take Menu
        // for their own panel, and holding OK on home means "talk to Rafael", so this is the way in for favorites.
        Tile edit = new Tile(this);
        TextView label = Hud.text(this, Hud.light, 26, Hud.MUTED, f.isEmpty() ? "+ ADD" : "EDIT");
        label.setGravity(Gravity.CENTER);
        edit.addView(label, new FrameLayout.LayoutParams(-1, -1));
        edit.setTag("fav:+");
        edit.setAlpha(0.55f);
        edit.onFocus = () -> { edit.setAlpha(1f); setPage(0); if (!quietFocus) { audio.sfx("move"); audio.sayName("fav_edit"); } focusKey = "fav:+"; };
        edit.onBlur = () -> edit.setAlpha(0.55f);
        edit.setOnClickListener(v -> {
            List<String> now = favorites();
            showAllApps(now.contains(lastFav) ? lastFav : now.isEmpty() ? null : now.get(0));
        });
        favRow.addView(edit, new LinearLayout.LayoutParams(Hud.px(120), Hud.px(200 * 9 / 16f + 36)));
        // The row's ends hold focus: Right past EDIT (or Left past the first favorite) used to jump to Continue watching.
        edit.setId(View.generateViewId());
        edit.setNextFocusRightId(edit.getId());
        if (firstFav != null) { firstFav.setId(View.generateViewId()); firstFav.setNextFocusLeftId(firstFav.getId()); }
        else edit.setNextFocusLeftId(edit.getId());
    }

    private static final android.graphics.ColorMatrixColorFilter DESAT;
    static { android.graphics.ColorMatrix m = new android.graphics.ColorMatrix(); m.setSaturation(0.45f); DESAT = new android.graphics.ColorMatrixColorFilter(m); }

    /** Unfocused banners sit back (dim, muted colour) so the voice core leads; the focused one lights up. */
    private static void dim(View t, ImageView img, boolean on, boolean animate) {
        float a = on ? 1f : 0.42f, sc = on ? 1.06f : 1f;
        img.setColorFilter(on ? null : DESAT);
        if (animate) t.animate().alpha(a).scaleX(sc).scaleY(sc).setDuration(200).start();
        else { t.setAlpha(a); t.setScaleX(sc); t.setScaleY(sc); }
    }

    private String voiceIdFor(String p) {
        for (String[] a : PINNED) if (a[0].equals(p)) return a[3];
        return "launch";   // any other app: a generic "Launching application."
    }

    private Tile bannerTile(String p, String key, int w, float scrollTo, LinearLayout row) {
        PackageManager pm = getPackageManager();
        Tile t = new Tile(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Drawable art = null;
        try {
            Intent li = pm.getLeanbackLaunchIntentForPackage(p);
            if (li != null) art = pm.getActivityBanner(li);
            if (art == null) art = pm.getApplicationBanner(p);
            if (art == null) { img.setScaleType(ImageView.ScaleType.FIT_CENTER); art = pm.getApplicationIcon(p); }
        } catch (Exception ignored) { }
        img.setImageDrawable(art);
        col.addView(img, new LinearLayout.LayoutParams(-1, Hud.px(w * 9 / 16f)));
        TextView n = Hud.text(this, Hud.semibold, 19, Hud.TEXT, labelOf(p));
        n.setSingleLine(true);
        n.setPadding(Hud.px(8), Hud.px(6), Hud.px(8), 0);
        col.addView(n);
        t.addView(col, new FrameLayout.LayoutParams(-1, -1));
        String tagKey = key + ":" + p;
        t.setTag(tagKey);
        dim(t, img, false, false);
        t.onFocus = () -> { dim(t, img, true, true); setPage(scrollTo); if (!quietFocus) { audio.sfx("move"); audio.sayName(p); } focusKey = tagKey; if ("fav".equals(key)) lastFav = p; };
        t.onBlur = () -> dim(t, img, false, true);
        t.setOnClickListener(x -> launch(p, voiceIdFor(p)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Hud.px(w), Hud.px(w * 9 / 16f + 36));
        lp.rightMargin = Hud.px(18);
        row.addView(t, lp);
        return t;
    }

    private void setPage(float y) {
        if (pageY == y) return;
        pageY = y;
        page.animate().translationY(Hud.px(y)).setDuration(450).setInterpolator(new android.view.animation.DecelerateInterpolator(2f)).start();
    }

    /** The package behind a focused app tile (favorites, recent, all apps), or null. */
    private static String pkgOf(View v) {
        if (v == null || !(v.getTag() instanceof String)) return null;
        String t = (String) v.getTag();
        for (String pre : new String[]{"fav:", "rec:", "all:"}) if (t.startsWith(pre) && !t.equals("fav:+")) return t.substring(pre.length());
        return null;
    }

    // ---------- continue watching ----------
    private void refreshWatch(boolean force) {
        if (!force && watchAt != 0 && SystemClock.elapsedRealtime() - watchAt < 120000) return;
        watchAt = SystemClock.elapsedRealtime();
        pool.execute(() -> { List<Watch.Item> items = Watch.load(this); ui.post(() -> buildWatch(items)); });
    }

    private void buildWatch(List<Watch.Item> items) {
        watchRow.removeAllViews();
        boolean any = Watch.stremioLinked(this) || Watch.traktLinked(this);
        Set<String> src = new java.util.LinkedHashSet<>();
        for (Watch.Item it : items) src.add(it.app);
        watchSub.setText(!any ? "LINK STREMIO OR TRAKT IN RAFAEL CFG" : items.isEmpty() ? "NOTHING IN PROGRESS" : "FROM " + android.text.TextUtils.join(" · ", src));
        if (items.isEmpty()) {
            Tile t = new Tile(this);
            TextView x = Hud.text(this, Hud.medium, 24, Hud.MUTED, any ? "Nothing in progress yet. Start a show in Stremio or Nuvio." : "Open Rafael CFG and link your Stremio account or Trakt.");
            x.setGravity(Gravity.CENTER_VERTICAL);
            x.setPadding(Hud.px(24), 0, Hud.px(24), 0);
            t.addView(x, new FrameLayout.LayoutParams(-1, -1));
            t.setTag("watch:none");
            t.onFocus = () -> { setPage(-790); if (!quietFocus) audio.sfx("move"); focusKey = "watch:none"; };
            t.setOnClickListener(v -> showConfig());
            watchRow.addView(t, new LinearLayout.LayoutParams(Hud.px(780), Hud.px(110)));
            return;
        }
        for (int i = 0; i < items.size() && i < 8; i++) posterTile(items.get(i), i);
    }

    private void posterTile(Watch.Item it, int i) {
        Tile t = new Tile(this);
        FrameLayout box = new FrameLayout(this);
        ImageView img = new ImageView(this);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        img.setBackgroundColor(0xFF0B1F2C);
        box.addView(img, new FrameLayout.LayoutParams(-1, -1));
        TextView name = Hud.text(this, Hud.semibold, 22, Hud.TEXT, it.title);
        name.setMaxLines(3);
        name.setPadding(Hud.px(10), 0, Hud.px(10), Hud.px(16));
        box.addView(name, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        TextView app = Hud.text(this, Hud.mono, 13, 0xFFCFF6FF, it.app);
        app.setBackgroundColor(0xCC01080C);
        app.setPadding(Hud.px(8), Hud.px(2), Hud.px(8), Hud.px(2));
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
        ap.leftMargin = Hud.px(8); ap.topMargin = Hud.px(8);
        box.addView(app, ap);
        View track = new View(this);
        track.setBackgroundColor(0x2EFFFFFF);
        box.addView(track, new FrameLayout.LayoutParams(-1, Hud.px(5), Gravity.BOTTOM));
        View bar = new View(this);
        bar.setBackgroundColor(Hud.GOLD);
        box.addView(bar, new FrameLayout.LayoutParams(Math.max(1, Math.round(Hud.px(178) * it.progress)), Hud.px(5), Gravity.BOTTOM | Gravity.START));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(box, new LinearLayout.LayoutParams(-1, Hud.px(267)));
        TextView sub = Hud.text(this, Hud.semibold, 18, Hud.MUTED, it.sub);
        sub.setSingleLine(true);
        sub.setPadding(Hud.px(8), Hud.px(6), Hud.px(8), 0);
        col.addView(sub);
        t.addView(col, new FrameLayout.LayoutParams(-1, -1));
        String key = "watch:" + i + ":" + it.title;
        t.setTag(key);
        t.setAlpha(0.75f);
        t.onFocus = () -> { t.setAlpha(1f); setPage(-790); if (!quietFocus) audio.sfx("move"); focusKey = key; };
        t.onBlur = () -> t.setAlpha(0.75f);
        t.setOnClickListener(v -> {
            audio.sfx("lock");
            speak("Answer", "Resuming " + it.title + ".", "resume");
            String pkg = "STREMIO".equals(it.app) ? "com.stremio.one" : "com.nuvio.tv";
            ui.postDelayed(() -> {
                try {
                    if (it.open == null) throw new Exception();
                    Intent g = new Intent(it.open);
                    g.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(g);
                } catch (Exception e) { launch(pkg, null); }
            }, 380);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Hud.px(178), Hud.px(300));
        lp.rightMargin = Hud.px(20);
        watchRow.addView(t, lp);
        if (it.poster != null) pool.execute(() -> {
            android.graphics.Bitmap b = Watch.image(this, it.poster, 180);
            if (b != null) ui.post(() -> { img.setImageBitmap(b); name.setVisibility(View.GONE); });
        });
    }

    /** Recently used TV apps (usage access granted over adb); falls back to the pinned apps. */
    private List<String> recentPackages() {
        List<String> out = new ArrayList<>();
        PackageManager pm = getPackageManager();
        try {
            UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
            long now = System.currentTimeMillis();
            List<UsageStats> st = usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, now - 30L * 86400000L, now);
            if (st != null) {
                Collections.sort(st, (a, b) -> Long.compare(b.getLastTimeUsed(), a.getLastTimeUsed()));
                Set<String> seen = new HashSet<>();
                for (UsageStats u : st) {
                    String p = u.getPackageName();
                    if (seen.contains(p) || p.equals(getPackageName()) || u.getTotalTimeInForeground() < 5000) continue;
                    if (pm.getLeanbackLaunchIntentForPackage(p) == null) continue;
                    if (p.equals("com.android.tv.settings") || p.startsWith("com.google.android.tvlauncher")) continue;
                    seen.add(p); out.add(p);
                }
            }
        } catch (Exception ignored) { }
        for (String[] a : PINNED) if (out.size() < 5 && !out.contains(a[0]) && pm.getLeanbackLaunchIntentForPackage(a[0]) != null) out.add(a[0]);
        return out;
    }

    // ---------- actions ----------
    private void launch(String pkg, String voiceId) {
        Intent i = getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) { notice("Notice", pkg + " is not installed.", "notinstalled", "notice"); return; }
        audio.sfx("lock");
        if (voiceId != null) {
            showSub("Answer", "Launching " + labelOf(pkg) + ".", false);
            if (Audio.on(this, Audio.LAUNCH)) audio.say(voiceId); else ui.postDelayed(this::hideSub, 2200);
        }
        Intent go = i;
        ui.postDelayed(() -> start(go), 380);
    }

    private String labelOf(String p) {
        try { return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(p, 0)).toString(); }
        catch (Exception e) { return p; }
    }

    private void start(Intent i) {
        try { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); } catch (Exception ignored) { }
    }

    private void notice(String tag, String text, String voiceId, String sfx) {
        audio.sfx(sfx);
        showSub(tag, text, "warn".equals(sfx));
        if (voiceId != null && Audio.on(this, Audio.VOICE)) ui.postDelayed(() -> audio.say(voiceId), 600);
        else ui.postDelayed(this::hideSub, 4000);
    }

    /** An action's answer: the exact text on screen, a generic clip with the same meaning (assets/voice/<id>.ogg). */
    private void speak(String tag, String text, String voiceId) {
        showSub(tag, text, false);
        if (Audio.on(this, Audio.VOICE)) audio.say(voiceId); else ui.postDelayed(this::hideSub, 3000);
    }

    /** Voice only, for actions whose result is a panel or screen rather than a line of text. */
    private void voice(String voiceId) { audio.say(voiceId); }

    private void showSub(String tag, String text, boolean warn) {
        int c = warn ? Hud.GOLD : Hud.LINE;
        subTag.setText("《" + tag + "》"); subTag.setTextColor(c);
        subText.setText(text);
        if (!"Listening".equals(tag)) addLog(tag, text, warn);
        for (View b : bars) b.setBackgroundColor(c);
        sub.setAlpha(0f); sub.setTranslationY(Hud.px(14));
        sub.setVisibility(View.VISIBLE);
        sub.animate().alpha(1f).translationY(0).setDuration(120).start();
        if (!Audio.on(this, Audio.VOICE)) ui.postDelayed(this::hideSub, 4000);
    }

    /** Appends a timestamped line to RAFAEL // LOG; keeps the newest five. */
    private void addLog(String tag, String text, boolean warn) {
        if (logList == null) return;
        LinearLayout e = new LinearLayout(this);
        e.setOrientation(LinearLayout.VERTICAL);
        e.setPadding(0, Hud.px(10), 0, 0);
        LinearLayout head = new LinearLayout(this);
        head.addView(Hud.text(this, Hud.mono, 13, Hud.DIM, new java.text.SimpleDateFormat("HH:mm:ss", Locale.US).format(new java.util.Date()) + "  "));
        head.addView(Hud.text(this, Hud.semibold, 14, warn ? Hud.GOLD : Hud.LINE, "《" + tag + "》"));
        e.addView(head);
        e.addView(Hud.text(this, Hud.medium, 18, 0xFFDDF7FF, text));
        logList.addView(e);
        while (logList.getChildCount() > 5) logList.removeViewAt(0);
    }

    private void hideSub() { sub.animate().alpha(0f).setDuration(150).withEndAction(() -> sub.setVisibility(View.GONE)).start(); }

    private final Runnable barTick = new Runnable() {
        @Override public void run() {
            for (View b : bars) b.setScaleY(0.25f + rnd.nextFloat() * 0.75f);
            ui.postDelayed(this, 90);
        }
    };

    private void setBars(boolean on) {
        ui.removeCallbacks(barTick);
        if (on) ui.post(barTick); else for (View b : bars) b.setScaleY(0.25f);
    }

    // ---------- live readouts, rolling digits, warnings ----------
    private void roll(TextView t, String finalText) {
        final String G = "#%&@$0123456789ABCDEFXZ<>/";
        final long t0 = SystemClock.uptimeMillis();
        t.setTag(finalText);
        ui.post(new Runnable() {
            @Override public void run() {
                if (!finalText.equals(t.getTag())) return;
                float k = Math.min(1f, (SystemClock.uptimeMillis() - t0) / 600f);
                int n = finalText.length(), locked = (int) (k * n);
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < n; i++) {
                    char ch = finalText.charAt(i);
                    s.append(i >= n - locked || ch == ' ' ? ch : G.charAt(rnd.nextInt(G.length())));
                }
                t.setText(s);
                if (k < 1f) ui.postDelayed(this, 42);
            }
        });
    }

    /**
     * Clean up: through the TV's own adb (same as the PC), force-stops every app except RAFAEL and the keyboard,
     * kills background processes and clears all app caches. Without adb trust it falls back to closing background apps.
     */
    private void cleanUp() {
        audio.sfx("lock");
        speak("Answer", "Cleaning up. Stopping apps and clearing caches…", "cleaning");
        long memBefore = memFreeMb(), diskBefore = storageFreeMb();
        pool.execute(() -> {
            int stopped = -1;
            String extra = "com.google.android.youtube.tv com.google.android.youtube.tvmusic com.android.vending com.google.android.play.games "
                    + "com.google.android.katniss com.google.android.tvrecommendations com.netflix.ninja com.amazon.amazonvideo.livingroom";
            String cmd = "all=\" $(pm list packages | cut -d: -f2 | tr '\\n' ' ') \"; n=0; "
                    + "for p in $(pm list packages -3 | cut -d: -f2) " + extra + "; do "
                    + "case \"$all\" in *\" $p \"*) ;; *) continue;; esac; "
                    + "case $p in io.rafael.home|*inputmethod*) continue;; esac; "
                    + "am force-stop $p; n=$((n+1)); done; am kill-all; pm trim-caches 999G; echo STOPPED $n";
            try {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("STOPPED (\\d+)").matcher(adbRun(cmd));
                if (m.find()) stopped = Integer.parseInt(m.group(1));
            } catch (Exception e) {
                android.util.Log.w("RAFAEL", "clean up over adb failed", e);
                Intent hs = new Intent("com.hisense.tv.protector.action.SPEEDUP");
                if (hs.resolveActivity(getPackageManager()) != null) {   // the TV's own Device Assistant optimizer
                    ui.post(() -> { hideSub(); start(hs); });
                    return;
                }
                ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                for (ApplicationInfo ai : getPackageManager().getInstalledApplications(0)) {
                    String p = ai.packageName;
                    if (p.equals(getPackageName()) || p.contains("inputmethod") || (ai.flags & ApplicationInfo.FLAG_PERSISTENT) != 0) continue;
                    try { am.killBackgroundProcesses(p); } catch (Exception ignored) { }
                }
            }
            int n = stopped;
            ui.postDelayed(() -> {
                long after = memFreeMb(), won = Math.max(0, after - memBefore), disk = Math.max(0, storageFreeMb() - diskBefore);
                refresh(true);
                String msg = n >= 0
                        ? "Clean up complete. Stopped " + n + " apps, cleared " + disk + " MB of cache, freed " + won + " MB of memory."
                        : "Partial clean up: freed " + won + " MB. Allow RAFAEL on the TV's debugging prompt for a full clean up.";
                showSub("Answer", msg, n < 0);
                if (Audio.on(this, Audio.VOICE)) audio.say(n >= 0 ? "clean" : "clean_partial"); else ui.postDelayed(this::hideSub, 6000);
            }, 1500);
        });
    }

    private static void deleteRecursive(java.io.File f) {
        java.io.File[] kids = f.listFiles();
        if (kids != null) for (java.io.File k : kids) { deleteRecursive(k); k.delete(); }
    }

    /** Lists the TV's HDMI and AV inputs top to bottom; OK switches to one. */
    private void showInputs() {
        FrameLayout o = openOverlay();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Hud.px(40), Hud.px(32), Hud.px(40), Hud.px(32));
        Hud.plate(box);
        box.addView(Hud.text(this, Hud.light, 44, Hud.TEXT, "RAFAEL // INPUTS"));
        TextView hint = Hud.text(this, Hud.mono, 16, Hud.DIM, "UP DOWN SELECT · OK SWITCH · BACK CLOSE");
        hint.setPadding(0, Hud.px(6), 0, Hud.px(20));
        box.addView(hint);
        List<View> chain = new ArrayList<>();
        android.media.tv.TvInputManager tim = (android.media.tv.TvInputManager) getSystemService(Context.TV_INPUT_SERVICE);
        List<android.media.tv.TvInputInfo> list = new ArrayList<>();
        if (tim != null) for (android.media.tv.TvInputInfo in : tim.getTvInputList())
            if (in.isPassthroughInput() && in.getType() != android.media.tv.TvInputInfo.TYPE_TUNER && !in.isHidden(this)) list.add(in);
        Collections.sort(list, (a, b) -> {
            int ta = a.getType() == android.media.tv.TvInputInfo.TYPE_HDMI ? 0 : 1, tb = b.getType() == android.media.tv.TvInputInfo.TYPE_HDMI ? 0 : 1;
            return ta != tb ? ta - tb : inputLabel(a).compareToIgnoreCase(inputLabel(b));
        });
        for (android.media.tv.TvInputInfo in : list) {
            String label = inputLabel(in);
            int st = tim.getInputState(in.getId());
            String state = st == android.media.tv.TvInputManager.INPUT_STATE_CONNECTED ? "CONNECTED"
                    : st == android.media.tv.TvInputManager.INPUT_STATE_CONNECTED_STANDBY ? "STANDBY" : "NO DEVICE";
            Tile t = new Tile(this);
            chain.add(t);
            String vid = "in_" + label.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
            t.onFocus = () -> { audio.sfx("move"); audio.sayName(vid); };
            t.setPadding(Hud.px(22), 0, Hud.px(22), 0);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(Hud.text(this, Hud.semibold, 28, Hud.TEXT, label), new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(Hud.text(this, Hud.mono, 20, st == android.media.tv.TvInputManager.INPUT_STATE_CONNECTED ? Hud.GOLD : Hud.DIM, state));
            t.addView(row, new FrameLayout.LayoutParams(-1, -1));
            String id = in.getId();
            t.setOnClickListener(v -> {
                closeOverlay();
                audio.sfx("lock");
                speak("Answer", "Switching to " + label + ".", "input");
                Intent go = new Intent(Intent.ACTION_VIEW, android.media.tv.TvContract.buildChannelUriForPassthroughInput(id));
                ui.postDelayed(() -> start(go), 380);
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Hud.px(640), Hud.px(72));
            p.bottomMargin = Hud.px(16);
            box.addView(t, p);
        }
        if (chain.isEmpty()) box.addView(Hud.text(this, Hud.medium, 24, Hud.MUTED, "No inputs found on this TV."));
        o.addView(box, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        chainVertical(chain);
        if (!chain.isEmpty()) chain.get(0).requestFocus();
    }

    private String inputLabel(android.media.tv.TvInputInfo in) {
        CharSequence c = in.loadCustomLabel(this);
        if (c == null || c.length() == 0) c = in.loadLabel(this);
        return c == null ? in.getId() : c.toString();
    }

    private long memFreeMb() {
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return mi.availMem / (1024 * 1024);
    }

    private long storageFreeMb() {
        StatFs s = new StatFs(Environment.getDataDirectory().getPath());
        return s.getAvailableBytes() / (1024 * 1024);
    }

    private void refresh(boolean animate) {
        long mem = memFreeMb(), sto = storageFreeMb();
        String[] link = link();
        String[] v = {String.valueOf(mem), String.format(Locale.US, "%.1f", sto / 1024f), link[0], "A" + android.os.Build.VERSION.RELEASE};
        if (linkUnit != null) linkUnit.setText(" " + link[1]);
        for (int i = 0; i < 4; i++) { if (animate) roll(chipValues[i], v[i]); else chipValues[i].setText(v[i]); }
        if (animate) roll(title, "RAFAEL");
        if (logList.getChildCount() == 0) {
            addLog("Notice", "Host analyzed. Rafael is online.", false);
            addLog("Answer", netLost ? "Network link lost." : "Systems ready.", netLost);
        }
        status.setText(mem < 200 || sto < 300 ? "ATTENTION REQUIRED" : "SYSTEM NOMINAL");
        status.setTextColor(mem < 200 || sto < 300 ? Hud.GOLD : Hud.LINE);
        if (Audio.on(this, Audio.WARN)) {
            if (mem < 120) warnOnce("unstable", "Warning", "System instability detected. An app has stopped responding. A restart is advised.", "warn");
            else if (mem < 200) warnOnce("ram", "Notice", "Available memory is below 200 MB. Closing background apps is recommended.", "notice");
            if (sto < 300) warnOnce("storage", "Warning", "Storage is almost full. Only 300 MB remain.", "warn");
        }
    }

    private void warnOnce(String id, String tag, String text, String sfx) {
        long now = System.currentTimeMillis(), last = Hud.prefs(this).getLong("warn_" + id, 0);
        if (now - last < COOLDOWN) return;
        Hud.prefs(this).edit().putLong("warn_" + id, now).apply();
        notice(tag, text, id, sfx);
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
            refresh(false);
            ui.postDelayed(this, 15000);
        }
    };

    /** LINK chip: LAN / WI-FI / OFFLINE, with ONLINE or NO INTERNET beside it. */
    private String[] link() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            android.net.NetworkCapabilities nc = n == null ? null : cm.getNetworkCapabilities(n);
            if (nc == null) return new String[]{"OFFLINE", "NO CONNECTION"};
            String type = nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET) ? "LAN"
                    : nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ? "WI-FI" : "LINK";
            boolean online = nc.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            return new String[]{type, online ? "ONLINE" : "NO INTERNET"};
        } catch (Exception e) { return new String[]{"?", ""}; }
    }

    private void registerNet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        netLost = cm.getActiveNetwork() == null;
        netCb = new ConnectivityManager.NetworkCallback() {
            @Override public void onLost(Network n) {
                ui.postDelayed(() -> {
                    if (cm.getActiveNetwork() != null || netLost) return;
                    netLost = true;
                    if (Audio.on(MainActivity.this, Audio.WARN)) notice("Notice", "Network connection lost. Attempting to reconnect.", "network", "notice");
                    refresh(false);
                }, 1500);
            }
            @Override public void onCapabilitiesChanged(Network n, android.net.NetworkCapabilities c) { ui.post(() -> refresh(false)); }
            @Override public void onAvailable(Network n) {
                ui.post(() -> {
                    if (!netLost) return;
                    netLost = false;
                    if (Audio.on(MainActivity.this, Audio.WARN)) notice("Notice", "Network connection restored.", "restored", "notice");
                    refresh(false);
                });
            }
        };
        try { cm.registerDefaultNetworkCallback(netCb); } catch (Exception ignored) { }
    }

    // ---------- overlays ----------
    private FrameLayout openOverlay() {
        closeOverlay();
        overlayBack = null; allAppsOpen = false; linkSession++;
        overlay = new FrameLayout(this);
        overlay.setBackgroundColor(0xE6010608);
        overlay.setClickable(true);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        trapFocus(true);   // arrows stay inside the panel, never reach the tiles behind it
        return overlay;
    }

    /** Put focus back on the tile you were on (falls back to the first tile), without the move tick. */
    private void restoreFocus() {
        View target = null;
        if (focusKey != null) {
            for (LinearLayout row : new LinearLayout[]{favRow, appRow, recentRow, watchRow})
                for (int i = 0; i < row.getChildCount() && target == null; i++)
                    if (focusKey.equals(row.getChildAt(i).getTag())) target = row.getChildAt(i);
        }
        if (target == null) target = favRow.getChildCount() > 0 ? favRow.getChildAt(0) : appRow.getChildCount() > 0 ? appRow.getChildAt(0) : null;
        if (target == null) return;
        quietFocus = true;
        target.requestFocus();
        quietFocus = false;
    }

    private void trapFocus(boolean on) {
        int mode = on ? ViewGroup.FOCUS_BLOCK_DESCENDANTS : ViewGroup.FOCUS_AFTER_DESCENDANTS;
        for (LinearLayout row : new LinearLayout[]{favRow, appRow, recentRow, watchRow}) row.setDescendantFocusability(mode);
    }

    /** Chain up/down between a panel's tiles explicitly, ends stopping at the first and last. */
    private static void chainVertical(List<View> tiles) {
        for (View v : tiles) if (v.getId() == View.NO_ID) v.setId(View.generateViewId());
        for (int i = 0; i < tiles.size(); i++) {
            View v = tiles.get(i);
            v.setNextFocusUpId(tiles.get(Math.max(0, i - 1)).getId());
            v.setNextFocusDownId(tiles.get(Math.min(tiles.size() - 1, i + 1)).getId());
            v.setNextFocusLeftId(v.getId());
            v.setNextFocusRightId(v.getId());
        }
    }

    private boolean closeOverlay() {
        linkSession++; allAppsOpen = false; overlayBack = null;
        if (overlay == null) return false;
        root.removeView(overlay);
        overlay = null;
        trapFocus(false);
        restoreFocus();
        return true;
    }

    private void showConfig() {
        FrameLayout o = openOverlay();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Hud.px(40), Hud.px(32), Hud.px(40), Hud.px(32));
        Hud.plate(box);
        box.addView(Hud.text(this, Hud.light, 44, Hud.TEXT, "RAFAEL // SETTINGS"));
        TextView hint = Hud.text(this, Hud.mono, 16, Hud.DIM, "OK TOGGLE · BACK CLOSE");
        hint.setPadding(0, Hud.px(6), 0, Hud.px(20));
        box.addView(hint);
        String[][] opts = {{Audio.NAV, "Navigation sounds"}, {Audio.NAMES, "Speak names"}, {Audio.LAUNCH, "Speak on app launch"}, {Audio.VOICE, "Voice alerts"}, {Audio.WARN, "Warnings"}, {Audio.MOTION, "Animated background"}, {Audio.SENSEI, "Call me Sensei (Japanese voice)"}};
        Tile first = null;
        List<View> chain = new java.util.ArrayList<>();
        for (String[] op : opts) {
            Tile t = new Tile(this);
            chain.add(t);
            t.onFocus = () -> { audio.sfx("move"); audio.sayName("opt_" + op[0]); };
            t.setPadding(Hud.px(22), 0, Hud.px(22), 0);
            LinearLayout in = new LinearLayout(this);
            in.setGravity(Gravity.CENTER_VERTICAL);
            in.addView(Hud.text(this, Hud.semibold, 28, Hud.TEXT, op[1]), new LinearLayout.LayoutParams(0, -2, 1));
            TextView val = Hud.text(this, Hud.mono, 26, Hud.GOLD, Audio.on(this, op[0]) ? "ON" : "OFF");
            in.addView(val);
            t.addView(in, new FrameLayout.LayoutParams(-1, -1));
            t.setOnClickListener(v -> {
                boolean nv = !Audio.on(this, op[0]);
                Audio.set(this, op[0], nv);
                val.setText(nv ? "ON" : "OFF");
                audio.sfx("move");
                audio.sayNameNow(nv ? "on" : "off");
                if (Audio.MOTION.equals(op[0])) bg.play(nv);
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Hud.px(640), Hud.px(72));
            p.bottomMargin = Hud.px(16);
            box.addView(t, p);
            if (first == null) first = t;
        }
        for (String svc : new String[]{"stremio", "trakt"}) {
            boolean st = "stremio".equals(svc);
            boolean linked = st ? Watch.stremioLinked(this) : Watch.traktLinked(this);
            String val = linked ? "LINKED" : (!st && !Watch.traktConfigured(this) ? "NO KEY" : "LINK");
            Tile t = new Tile(this);
            chain.add(t);
            t.onFocus = () -> audio.sfx("move");
            t.setPadding(Hud.px(22), 0, Hud.px(22), 0);
            LinearLayout in = new LinearLayout(this);
            in.setGravity(Gravity.CENTER_VERTICAL);
            in.addView(Hud.text(this, Hud.semibold, 28, Hud.TEXT, st ? "Stremio account" : "Trakt (Nuvio)"), new LinearLayout.LayoutParams(0, -2, 1));
            in.addView(Hud.text(this, Hud.mono, 26, linked ? Hud.GOLD : Hud.MUTED, linked ? val + " \u00b7 OK UNLINKS" : val));
            t.addView(in, new FrameLayout.LayoutParams(-1, -1));
            t.setOnClickListener(v -> {
                if (st ? Watch.stremioLinked(this) : Watch.traktLinked(this)) { Watch.signOut(this, st); refreshWatch(true); showConfig(); voice("unlinked"); return; }
                if (st) showStremioLink(); else showTraktLink();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Hud.px(640), Hud.px(72));
            p.bottomMargin = Hud.px(16);
            box.addView(t, p);
        }
        o.addView(box, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        chainVertical(chain);
        if (first != null) first.requestFocus();
    }

    private void showAllApps(String focusPkg) {
        FrameLayout o = openOverlay();
        allAppsOpen = true;
        ScrollView sv = new ScrollView(this);
        sv.setClipChildren(false);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setClipChildren(false);
        TextView head = Hud.text(this, Hud.mono, 18, Hud.LINE, "ALL APPS   ·   HOLD OK FOR OPTIONS   ·   BACK CLOSE");
        head.setLetterSpacing(0.12f);
        head.setPadding(Hud.px(110), Hud.px(60), Hud.px(110), 0);
        wrap.addView(head);
        GridLayout g = new GridLayout(this);
        g.setColumnCount(5);
        g.setClipChildren(false);
        g.setPadding(Hud.px(110), Hud.px(40), Hud.px(110), Hud.px(80));
        PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(q, 0);
        Collections.sort(apps, (a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        List<String> fav = favorites();
        Tile first = null, target = null;
        for (ResolveInfo r : apps) {
            ApplicationInfo ai = r.activityInfo.applicationInfo;
            if (ai.packageName.equals(getPackageName())) continue;
            Tile t = new Tile(this);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            FrameLayout pic = new FrameLayout(this);
            ImageView img = new ImageView(this);
            Drawable art = r.activityInfo.loadBanner(pm);
            if (art == null) art = ai.loadBanner(pm);
            img.setScaleType(art != null ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
            img.setImageDrawable(art != null ? art : r.loadIcon(pm));
            pic.addView(img, new FrameLayout.LayoutParams(-1, -1));
            String pkg = ai.packageName;
            if (fav.contains(pkg)) {
                TextView star = Hud.text(this, Hud.mono, 13, 0xFF02090B, "FAVORITE");
                star.setBackgroundColor(Hud.GOLD);
                star.setPadding(Hud.px(8), Hud.px(2), Hud.px(8), Hud.px(2));
                FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
                sp.topMargin = Hud.px(8); sp.rightMargin = Hud.px(8);
                pic.addView(star, sp);
            }
            col.addView(pic, new LinearLayout.LayoutParams(-1, Hud.px(150)));
            TextView n = Hud.text(this, Hud.semibold, 22, Hud.TEXT, r.loadLabel(pm).toString());
            n.setSingleLine(true);
            n.setPadding(Hud.px(10), Hud.px(8), Hud.px(10), 0);
            col.addView(n);
            t.addView(col, new FrameLayout.LayoutParams(-1, -1));
            t.setTag("all:" + pkg);
            t.setOnClickListener(v -> { closeOverlay(); launch(pkg, voiceIdFor(pkg)); });
            t.onFocus = () -> { audio.sfx("move"); audio.sayName(pkg); };
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = Hud.px(316); p.height = Hud.px(200);
            p.setMargins(0, 0, Hud.px(30), Hud.px(36));
            g.addView(t, p);
            if (first == null) first = t;
            if (pkg.equals(focusPkg)) target = t;
        }
        wrap.addView(g);
        sv.addView(wrap);
        o.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        Tile f = target != null ? target : first;
        if (f != null) f.requestFocus();
    }

    // ---------- app options (like Google TV's long press) ----------
    private void showAppOptions(String pkg, boolean fromAll) {
        FrameLayout o = openOverlay();
        if (fromAll) overlayBack = () -> showAllApps(pkg);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Hud.px(40), Hud.px(32), Hud.px(40), Hud.px(32));
        Hud.plate(box);
        box.addView(Hud.text(this, Hud.light, 44, Hud.TEXT, labelOf(pkg).toUpperCase(Locale.US)));
        TextView hint = Hud.text(this, Hud.mono, 16, Hud.DIM, "OK SELECT · BACK CLOSE");
        hint.setPadding(0, Hud.px(6), 0, Hud.px(20));
        box.addView(hint);
        List<String> fav = favorites();
        boolean isFav = fav.contains(pkg);
        int idx = fav.indexOf(pkg);
        boolean system = false;
        try { system = (getPackageManager().getApplicationInfo(pkg, 0).flags & ApplicationInfo.FLAG_SYSTEM) != 0; } catch (Exception ignored) { }
        List<String> labels = new ArrayList<>();
        List<Runnable> acts = new ArrayList<>();
        labels.add("Open"); acts.add(() -> { closeOverlay(); launch(pkg, voiceIdFor(pkg)); });
        labels.add(isFav ? "Remove from favorites" : "Add to favorites");
        acts.add(() -> {
            List<String> f = favorites();
            if (f.contains(pkg)) { f.remove(pkg); voice("fav_remove"); }
            else if (f.size() >= 8) { speak("Notice", "Favorites hold 8 apps. Remove one first.", "fav_full"); return; }
            else { f.add(pkg); voice("fav_add"); }
            saveFavorites(f); buildFavorites(); showAppOptions(pkg, fromAll);
        });
        if (isFav && idx > 0) { labels.add("Move left"); acts.add(() -> moveFavorite(pkg, -1, fromAll)); }
        if (isFav && idx < fav.size() - 1) { labels.add("Move right"); acts.add(() -> moveFavorite(pkg, 1, fromAll)); }
        labels.add("Force stop"); acts.add(() -> forceStop(pkg));
        labels.add("App info"); acts.add(() -> { closeOverlay(); voice("appinfo"); start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + pkg))); });
        if (!system) { labels.add("Uninstall"); acts.add(() -> { closeOverlay(); voice("uninstall"); start(new Intent(Intent.ACTION_DELETE, android.net.Uri.parse("package:" + pkg))); }); }
        List<View> chain = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            Tile t = new Tile(this);
            chain.add(t);
            t.onFocus = () -> audio.sfx("move");
            t.setPadding(Hud.px(22), 0, Hud.px(22), 0);
            TextView l = Hud.text(this, Hud.semibold, 28, "Uninstall".equals(labels.get(i)) ? Hud.GOLD : Hud.TEXT, labels.get(i));
            l.setGravity(Gravity.CENTER_VERTICAL);
            t.addView(l, new FrameLayout.LayoutParams(-1, -1));
            Runnable r = acts.get(i);
            t.setOnClickListener(v -> r.run());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Hud.px(560), Hud.px(68));
            p.bottomMargin = Hud.px(14);
            box.addView(t, p);
        }
        o.addView(box, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        chainVertical(chain);
        chain.get(0).requestFocus();
    }

    private void moveFavorite(String pkg, int d, boolean fromAll) {
        List<String> f = favorites();
        int i = f.indexOf(pkg), j = i + d;
        if (i < 0 || j < 0 || j >= f.size()) return;
        Collections.swap(f, i, j);
        voice(d < 0 ? "move_left" : "move_right");
        saveFavorites(f); buildFavorites(); showAppOptions(pkg, fromAll);
    }

    /** Runs a shell command on the TV itself; the first time, the TV asks to allow RAFAEL (tick Always allow). */
    private String adbRun(String cmd) throws Exception {
        if (!Hud.prefs(this).getBoolean("adb_ok", false))
            ui.post(() -> speak("Notice", "On the TV prompt, tick Always allow, then OK.", "adb_prompt"));
        String r = adb.shell(cmd, 45000);
        Hud.prefs(this).edit().putBoolean("adb_ok", true).apply();
        return r;
    }

    private void forceStop(String pkg) {
        closeOverlay();
        String name = labelOf(pkg);
        showSub("Answer", "Stopping " + name + "…", false);
        pool.execute(() -> {
            boolean ok;
            try { adbRun("am force-stop " + pkg); ok = true; } catch (Exception e) { android.util.Log.w("RAFAEL", "force stop over adb failed", e); ok = false; }
            boolean done = ok;
            ui.post(() -> {
                if (done) { speak("Answer", name + " stopped.", "stopped"); return; }
                speak("Notice", "RAFAEL could not stop " + name + " directly. Opening App info: choose Force stop.", "stop_fail");
                ui.postDelayed(() -> start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + pkg))), 1800);
            });
        });
    }

    // ---------- linking accounts for Continue watching ----------
    private LinearLayout linkPanel(String title, TextView step, TextView code, ImageView qr) {
        FrameLayout o = openOverlay();
        overlayBack = this::showConfig;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(Hud.px(48), Hud.px(36), Hud.px(48), Hud.px(36));
        Hud.plate(box);
        box.setFocusable(true);
        box.addView(Hud.text(this, Hud.light, 44, Hud.TEXT, title));
        TextView hint = Hud.text(this, Hud.mono, 16, Hud.DIM, "BACK CANCELS");
        hint.setPadding(0, Hud.px(6), 0, Hud.px(20));
        box.addView(hint);
        if (qr != null) {
            qr.setBackgroundColor(0xFFFFFFFF);
            qr.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(Hud.px(280), Hud.px(280));
            qp.bottomMargin = Hud.px(20);
            box.addView(qr, qp);
        }
        code.setLetterSpacing(0.2f);
        box.addView(code);
        step.setGravity(Gravity.CENTER_HORIZONTAL);
        step.setPadding(0, Hud.px(16), 0, 0);
        box.addView(step, new LinearLayout.LayoutParams(Hud.px(760), -2));
        o.addView(box, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        box.requestFocus();
        return box;
    }

    private void showStremioLink() {
        TextView step = Hud.text(this, Hud.medium, 24, 0xFFDDF7FF, "Getting a code…");
        TextView code = Hud.text(this, Hud.mono, 64, Hud.GOLD, "");
        ImageView qr = new ImageView(this);
        linkPanel("LINK STREMIO", step, code, qr);
        int my = linkSession;
        pool.execute(() -> {
            try {
                String[] c = Watch.stremioLinkCreate();
                android.graphics.Bitmap q = Watch.image(this, c[2], 600);
                ui.post(() -> {
                    if (my != linkSession) return;
                    code.setText(c[0]);
                    voice("link_scan");
                    step.setText("Scan the code with your phone, or open " + c[1].replace("https://", "") + ". Sign in to Stremio there and approve. RAFAEL only receives a session key, never your password.");
                    if (q != null) { android.graphics.drawable.BitmapDrawable d = new android.graphics.drawable.BitmapDrawable(getResources(), q); d.setFilterBitmap(false); qr.setImageDrawable(d); }
                });
                long end = SystemClock.elapsedRealtime() + 5 * 60000L;
                while (my == linkSession && SystemClock.elapsedRealtime() < end) {
                    Thread.sleep(3000);
                    if (my != linkSession) return;
                    if (Watch.stremioLinkPoll(this, c[0])) {
                        ui.post(() -> { if (my != linkSession) return; closeOverlay(); notice("Notice", "Stremio linked. Continue watching is filling in.", "linked", "notice"); refreshWatch(true); });
                        return;
                    }
                }
                ui.post(() -> { if (my == linkSession) step.setText("The code expired. Press Back and try again."); });
            } catch (Exception e) {
                ui.post(() -> { if (my == linkSession) step.setText("Could not reach Stremio. Check the network and try again."); });
            }
        });
    }

    private void showTraktLink() {
        if (!Watch.traktConfigured(this)) {
            speak("Notice", "Trakt needs its free API keys first: see secrets.properties in the README.", "trakt_keys");
            ui.postDelayed(this::hideSub, 5000);
            return;
        }
        TextView step = Hud.text(this, Hud.medium, 24, 0xFFDDF7FF, "Getting a code…");
        TextView code = Hud.text(this, Hud.mono, 72, Hud.GOLD, "");
        linkPanel("LINK TRAKT", step, code, null);
        int my = linkSession;
        pool.execute(() -> {
            try {
                String[] c = Watch.traktDeviceCode(this);
                ui.post(() -> {
                    if (my != linkSession) return;
                    code.setText(c[0]);
                    voice("link_scan");
                    step.setText("On your phone open " + c[1].replace("https://", "") + ", sign in to Trakt and enter this code.");
                });
                long every = Math.max(5, Integer.parseInt(c[3])) * 1000L, end = SystemClock.elapsedRealtime() + Integer.parseInt(c[4]) * 1000L;
                while (my == linkSession && SystemClock.elapsedRealtime() < end) {
                    Thread.sleep(every);
                    if (my != linkSession) return;
                    if (Watch.traktDevicePoll(this, c[2])) {
                        ui.post(() -> { if (my != linkSession) return; closeOverlay(); notice("Notice", "Trakt linked. Continue watching is filling in.", "linked", "notice"); refreshWatch(true); });
                        return;
                    }
                }
                ui.post(() -> { if (my == linkSession) step.setText("The code expired. Press Back and try again."); });
            } catch (Exception e) {
                ui.post(() -> { if (my == linkSession) step.setText("Could not reach Trakt. Check the keys and the network."); });
            }
        });
    }

    // ---------- lifecycle ----------
    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        buildRecent();
        buildFavorites();
        refreshWatch(false);
        bg.play(Audio.on(this, Audio.MOTION));
        registerNet();
        ui.removeCallbacks(tick);
        ui.post(tick);
        refresh(true);
        long bootAt = (System.currentTimeMillis() - SystemClock.elapsedRealtime()) / 60000L;
        if (SystemClock.elapsedRealtime() < 15 * 60000L && Hud.prefs(this).getLong("boot_said", -1) != bootAt) {
            Hud.prefs(this).edit().putLong("boot_said", bootAt).apply();
            ui.postDelayed(() -> notice("Notice", "System online. Welcome back.", "boot", "boot"), 800);
        }
        if (overlay == null) ui.post(this::restoreFocus);
    }

    @Override protected void onPause() {
        super.onPause();
        resumed = false;
        ui.removeCallbacks(tick);
        if (netCb != null) {
            try { ((ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE)).unregisterNetworkCallback(netCb); } catch (Exception ignored) { }
            netCb = null;
        }
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        closeOverlay();   // Home pressed while already home: back to the main screen
        if (handleAction(i)) return;
        focusKey = null;  // Home goes back to the top: first favorite
        setPage(0);
        ui.post(this::restoreFocus);
    }

    /** am start -n io.rafael.home/.MainActivity --es rafael_action clean|analysis|adbkey   (also used by voice: "clean up", "take over") */
    private boolean handleAction(Intent i) {
        String a = i == null ? null : i.getStringExtra("rafael_action");
        if (a == null) return false;
        i.removeExtra("rafael_action");
        if ("clean".equals(a)) ui.postDelayed(this::cleanUp, 600);
        if ("analysis".equals(a)) ui.postDelayed(this::analysis, 600);
        if ("takeover".equals(a)) ui.postDelayed(this::takeOver, 600);
        if ("adbkey".equals(a)) {   // ask the TV to trust RAFAEL again (to tick "Always allow")
            Hud.prefs(this).edit().putBoolean("adb_ok", false).apply();
            pool.execute(() -> {
                adb.resetKey();
                boolean ok;
                try { ok = adbRun("echo ok").trim().equals("ok"); } catch (Exception e) { android.util.Log.w("RAFAEL", "adb trust", e); ok = false; }
                boolean r = ok;
                ui.post(() -> speak(r ? "Answer" : "Notice", r ? "RAFAEL is allowed. Clean up can now stop apps." : "The TV did not allow RAFAEL.", r ? "adb_ok" : "adb_no"));
            });
        }
        return true;
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BACK) {   // never leave the home screen
            if (overlayBack != null) { Runnable r = overlayBack; overlayBack = null; r.run(); } else closeOverlay();
            return true;
        }
        if (code == KeyEvent.KEYCODE_MENU) {
            String pk = overlay == null || allAppsOpen ? pkgOf(getCurrentFocus()) : null;
            if (pk != null) showAppOptions(pk, allAppsOpen); else if (overlay == null) showConfig();
            return true;
        }
        return super.onKeyDown(code, e);
    }

    @Override protected void onDestroy() { super.onDestroy(); audio.release(); ui.removeCallbacksAndMessages(null); }
}
