package io.rafael.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.util.HashMap;
import java.util.Map;

/** UI sounds (SoundPool) and voice lines (MediaPlayer), each gated by its own setting. */
final class Audio {
    static final String NAV = "nav_sounds", NAMES = "speak_names", LAUNCH = "launch_voice", VOICE = "voice", WARN = "warnings", MOTION = "motion", SENSEI = "sensei";

    private final Context ctx;
    private final SoundPool pool;
    private final Map<String, Integer> ids = new HashMap<>();
    private MediaPlayer voice, name;
    private final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingName;
    private String next;                       // the line waiting for the current one to finish (latest wins)
    private float[] env;                       // loudness of the clip now playing, 30 per second
    private final Map<String, float[]> envs = new HashMap<>();
    Runnable onVoiceStart, onVoiceEnd;

    Audio(Context c) {
        ctx = c.getApplicationContext();
        pool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        for (String n : new String[]{"move", "lock", "notice", "warn", "boot"}) {
            try (AssetFileDescriptor fd = ctx.getAssets().openFd("sfx/" + n + ".ogg")) {
                ids.put(n, pool.load(fd, 1));
            } catch (Exception ignored) { }
        }
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(ctx.getAssets().open("voice/env.txt")))) {
            for (String line; (line = r.readLine()) != null; ) {
                int sp = line.indexOf(' ');
                if (sp < 0) continue;
                String[] v = line.substring(sp + 1).split(",");
                float[] e = new float[v.length];
                for (int i = 0; i < v.length; i++) e[i] = Float.parseFloat(v[i]);
                envs.put(line.substring(0, sp), e);
            }
        } catch (Exception ignored) { }
    }

    /** How loud Rafael is right now (0..1), or -1 when not speaking: drives the voice core's pulse. */
    float level() {
        MediaPlayer v = voice; float[] e = env;
        if (v == null || e == null) return -1f;
        try {
            if (!v.isPlaying()) return -1f;
            int i = v.getCurrentPosition() * 30 / 1000;
            return i < e.length ? e[i] : 0f;
        } catch (Exception ex) { return -1f; }
    }

    static boolean on(Context c, String key) {
        SharedPreferences p = Hud.prefs(c);
        return p.getBoolean(key, !NAV.equals(key) && !LAUNCH.equals(key) && !SENSEI.equals(key));   // navigation sounds, launch voice and Sensei start OFF, the rest (speak names too) ON
    }

    static void set(Context c, String key, boolean v) { Hud.prefs(c).edit().putBoolean(key, v).apply(); }

    /** A UI sound. "move" plays only with navigation sounds on; the others follow the voice/warnings settings of their caller. */
    void sfx(String name) {
        if ("move".equals(name) && !on(ctx, NAV)) return;
        Integer id = ids.get(name);
        float v = "move".equals(name) ? 0.12f : 0.45f;   // navigation tick stays subtle
        if (id != null) pool.play(id, v, v, 1, 0, 1f);
    }

    /** Plays assets/voice/<id>.ogg if the voice is on. Rafael never talks over himself: a line asked for
     *  while another plays waits for it to finish; if several wait, only the latest is kept. */
    void say(String id) {
        if (!on(ctx, VOICE)) return;
        if (voice != null) { next = id; return; }
        play(id);
    }

    private void play(String line) {
        stopName();
        String id = on(ctx, SENSEI) && envs.containsKey(line + "_ja") ? line + "_ja" : line;   // "Call me Sensei": the Japanese take, when there is one
        try (AssetFileDescriptor fd = ctx.getAssets().openFd("voice/" + id + ".ogg")) {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)   // assistant stream sits at 3/15 on this TV
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            mp.setOnCompletionListener(m -> {
                try { m.release(); } catch (Exception ignored) { }
                if (voice == m) voice = null;
                String n = next; next = null;
                if (n != null) play(n);                          // the caption already shows the newer line
                else if (onVoiceEnd != null) onVoiceEnd.run();
            });
            mp.setOnPreparedListener(m -> { m.start(); if (onVoiceStart != null) onVoiceStart.run(); });
            mp.prepareAsync();
            voice = mp;
            env = envs.get(id);
        } catch (Exception e) {
            voice = null;
            String n = next; next = null;
            if (n != null) play(n); else if (onVoiceEnd != null) onVoiceEnd.run();
        }
    }

    /** Says a tile or option name (assets/voice/names/<id>.ogg) once focus rests on it for a moment. */
    void sayName(String id) {
        if (pendingName != null) h.removeCallbacks(pendingName);
        pendingName = null;
        if (id == null || !on(ctx, NAMES)) return;
        pendingName = () -> playName(id);
        h.postDelayed(pendingName, 220);
    }

    /** Says a name right away (used for "On" / "Off"). */
    void sayNameNow(String id) { if (on(ctx, NAMES)) playName(id); }

    private void playName(String id) {
        if (voice != null) return;                 // never talk over Rafael's own lines
        stopName();
        try (AssetFileDescriptor fd = ctx.getAssets().openFd("voice/names/" + id + ".ogg")) {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            mp.setVolume(0.85f, 0.85f);
            mp.setOnCompletionListener(m -> stopName());
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.prepareAsync();
            name = mp;
        } catch (Exception ignored) { }   // no clip for this app: the tick is enough
    }

    private void stopName() {
        if (name != null) { try { name.release(); } catch (Exception ignored) { } name = null; }
    }

    static boolean hasVoice(Context c, String id) {
        try (AssetFileDescriptor fd = c.getAssets().openFd("voice/" + id + ".ogg")) { return fd != null; }
        catch (Exception e) { return false; }
    }

    /** Silences Rafael now and drops any waiting line (listening, leaving home). */
    void stopVoice() {
        next = null;
        stopName();
        if (voice != null) { try { voice.release(); } catch (Exception ignored) { } voice = null; }
    }

    void release() { stopVoice(); pool.release(); }
}
