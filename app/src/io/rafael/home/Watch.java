package io.rafael.home;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TimeZone;

/** "Continue watching": the Stremio library (device-linked account) and Trakt playback (Nuvio, Stremio scrobbles). */
final class Watch {
    static final class Item {
        String title, sub, poster, app, imdb;
        float progress;
        long at;
        Intent open;
    }

    // ---------- keys (secrets.properties, baked into the APK at build time, never committed) ----------
    private static Properties secrets;
    static String secret(Context c, String k) {
        if (secrets == null) {
            secrets = new Properties();
            try (InputStream i = c.getAssets().open("secrets.properties")) { secrets.load(i); } catch (Exception ignored) { }
        }
        String v = secrets.getProperty(k, "").trim();
        return v.isEmpty() ? null : v;
    }

    static boolean stremioLinked(Context c) { return Hud.prefs(c).getString("stremio_auth", null) != null; }
    static boolean traktLinked(Context c) { return Hud.prefs(c).getString("trakt_token", null) != null; }
    static boolean traktConfigured(Context c) { return secret(c, "trakt.client_id") != null && secret(c, "trakt.client_secret") != null; }

    // ---------- loading (background thread) ----------
    static List<Item> load(Context c) {
        List<Item> all = new ArrayList<>();
        try { if (stremioLinked(c)) all.addAll(stremio(c)); } catch (Exception ignored) { }
        try { if (traktLinked(c) && traktConfigured(c)) all.addAll(trakt(c)); } catch (Exception ignored) { }
        Collections.sort(all, (a, b) -> Long.compare(b.at, a.at));
        List<Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Item i : all) {
            String key = i.imdb != null ? i.imdb : i.title.toLowerCase(Locale.US);
            if (seen.add(key)) out.add(i);
            if (out.size() >= 12) break;
        }
        return out;
    }

    private static List<Item> stremio(Context c) throws Exception {
        JSONObject req = new JSONObject().put("authKey", Hud.prefs(c).getString("stremio_auth", "")).put("collection", "libraryItem").put("all", true);
        JSONObject res = new JSONObject(http("https://api.strem.io/api/datastoreGet", "POST", req.toString(), null));
        if (res.has("error") && !res.isNull("error")) {
            JSONObject e = res.optJSONObject("error");
            if (e != null && e.optInt("code") == 1) Hud.prefs(c).edit().remove("stremio_auth").apply();   // signed out elsewhere
            return new ArrayList<>();
        }
        JSONArray arr = res.getJSONArray("result");
        List<Item> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o.optBoolean("removed") || o.optBoolean("temp") && o.optJSONObject("state") == null) continue;
            JSONObject st = o.optJSONObject("state");
            if (st == null) continue;
            long off = st.optLong("timeOffset"), dur = st.optLong("duration");
            if (off <= 0 || dur <= 0 || off > dur * 0.95) continue;
            Item it = new Item();
            it.title = o.optString("name");
            it.imdb = o.optString("_id");
            it.poster = o.optString("poster", null);
            it.app = "STREMIO";
            it.progress = Math.min(1f, off / (float) dur);
            it.at = iso(st.optString("lastWatched", o.optString("_mtime")));
            String type = o.optString("type"), vid = st.optString("video_id", "");
            int season = st.optInt("season"), ep = st.optInt("episode");
            it.sub = "series".equals(type) && ep > 0 ? "S" + season + " · E" + ep : ((dur - off) / 60000) + "M LEFT";
            String path = "/detail/" + type + "/" + it.imdb + (vid.isEmpty() ? "" : "/" + Uri.encode(vid));
            it.open = new Intent(Intent.ACTION_VIEW, Uri.parse("stremio://" + path)).setPackage("com.stremio.one");
            out.add(it);
        }
        return out;
    }

    private static List<Item> trakt(Context c) throws Exception {
        String body = http("https://api.trakt.tv/sync/playback?limit=20", "GET", null, traktToken(c));
        JSONArray arr = new JSONArray(body);
        List<Item> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Item it = new Item();
            it.progress = (float) (o.optDouble("progress", 0) / 100.0);
            if (it.progress >= 0.95f) continue;
            it.at = iso(o.optString("paused_at"));
            it.app = "NUVIO";
            JSONObject ids;
            String kind;
            if ("episode".equals(o.optString("type"))) {
                JSONObject show = o.getJSONObject("show"), ep = o.getJSONObject("episode");
                it.title = show.optString("title");
                it.sub = "S" + ep.optInt("season") + " · E" + ep.optInt("number");
                ids = show.getJSONObject("ids"); kind = "tv";
            } else {
                JSONObject m = o.getJSONObject("movie");
                it.title = m.optString("title");
                it.sub = Math.round((1 - it.progress) * 100) + "% LEFT";
                ids = m.getJSONObject("ids"); kind = "movie";
            }
            it.imdb = ids.optString("imdb", null);
            it.poster = tmdbPoster(c, kind, ids.optInt("tmdb"));
            Intent go = c.getPackageManager().getLeanbackLaunchIntentForPackage("com.nuvio.tv");
            it.open = go;
            out.add(it);
        }
        return out;
    }

    private static String tmdbPoster(Context c, String kind, int id) {
        if (id <= 0) return null;
        SharedPreferences p = Hud.prefs(c);
        String key = "tmdb_" + kind + "_" + id, cached = p.getString(key, null);
        if (cached != null) return cached.isEmpty() ? null : cached;
        String k = secret(c, "tmdb.key");
        if (k == null) return null;
        try {
            boolean bearer = k.length() > 40;   // v4 read token vs v3 api key
            String url = "https://api.themoviedb.org/3/" + kind + "/" + id + (bearer ? "" : "?api_key=" + k);
            JSONObject o = new JSONObject(http(url, "GET", null, bearer ? "Bearer " + k : null));
            String path = o.optString("poster_path", "");
            String full = path.isEmpty() ? "" : "https://image.tmdb.org/t/p/w185" + path;
            p.edit().putString(key, full).apply();
            return full.isEmpty() ? null : full;
        } catch (Exception e) { return null; }
    }

    // ---------- Stremio device link (code + QR, approved on a phone) ----------
    static String[] stremioLinkCreate() throws Exception {
        JSONObject r = new JSONObject(http("https://link.stremio.com/api/v2/create?type=Create", "GET", null, null)).getJSONObject("result");
        return new String[]{r.getString("code"), r.getString("link"), r.optString("qrcode")};
    }

    /** Returns true once the code was approved and the session key is stored. */
    static boolean stremioLinkPoll(Context c, String code) {
        try {
            JSONObject o = new JSONObject(http("https://link.stremio.com/api/v2/read?type=Read&code=" + Uri.encode(code), "GET", null, null));
            JSONObject r = o.optJSONObject("result");
            if (r == null || !r.has("authKey")) return false;
            Hud.prefs(c).edit().putString("stremio_auth", r.getString("authKey")).apply();
            return true;
        } catch (Exception e) { return false; }
    }

    // ---------- Trakt device auth ----------
    /** {user_code, verification_url, device_code, interval seconds, expires seconds} */
    static String[] traktDeviceCode(Context c) throws Exception {
        JSONObject req = new JSONObject().put("client_id", secret(c, "trakt.client_id"));
        JSONObject o = new JSONObject(http("https://api.trakt.tv/oauth/device/code", "POST", req.toString(), null));
        return new String[]{o.getString("user_code"), o.getString("verification_url"), o.getString("device_code"),
                String.valueOf(o.optInt("interval", 5)), String.valueOf(o.optInt("expires_in", 600))};
    }

    static boolean traktDevicePoll(Context c, String deviceCode) {
        try {
            JSONObject req = new JSONObject().put("code", deviceCode).put("client_id", secret(c, "trakt.client_id")).put("client_secret", secret(c, "trakt.client_secret"));
            JSONObject o = new JSONObject(http("https://api.trakt.tv/oauth/device/token", "POST", req.toString(), null));
            storeTrakt(c, o);
            return true;
        } catch (Exception e) { return false; }   // 400 = still pending
    }

    private static void storeTrakt(Context c, JSONObject o) throws Exception {
        long exp = (o.optLong("created_at", System.currentTimeMillis() / 1000) + o.optLong("expires_in", 7776000)) * 1000;
        Hud.prefs(c).edit().putString("trakt_token", o.getString("access_token")).putString("trakt_refresh", o.getString("refresh_token"))
                .putLong("trakt_exp", exp).apply();
    }

    private static String traktToken(Context c) throws Exception {
        SharedPreferences p = Hud.prefs(c);
        if (System.currentTimeMillis() > p.getLong("trakt_exp", 0) - 86400000L) {
            JSONObject req = new JSONObject().put("refresh_token", p.getString("trakt_refresh", "")).put("client_id", secret(c, "trakt.client_id"))
                    .put("client_secret", secret(c, "trakt.client_secret")).put("redirect_uri", "urn:ietf:wg:oauth:2.0:oob").put("grant_type", "refresh_token");
            storeTrakt(c, new JSONObject(http("https://api.trakt.tv/oauth/token", "POST", req.toString(), null)));
        }
        return "Bearer " + p.getString("trakt_token", "");
    }

    static void signOut(Context c, boolean stremio) {
        if (stremio) Hud.prefs(c).edit().remove("stremio_auth").apply();
        else Hud.prefs(c).edit().remove("trakt_token").remove("trakt_refresh").remove("trakt_exp").apply();
    }

    // ---------- http ----------
    private static Context appCtx;
    static void init(Context c) { appCtx = c.getApplicationContext(); }

    static String http(String url, String method, String json, String auth) throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(8000); h.setReadTimeout(12000);
        h.setRequestMethod(method);
        h.setRequestProperty("User-Agent", "RAFAEL-TV/1.0");
        if (url.contains("api.trakt.tv")) {
            h.setRequestProperty("trakt-api-version", "2");
            if (appCtx != null) h.setRequestProperty("trakt-api-key", String.valueOf(secret(appCtx, "trakt.client_id")));
        }
        if (auth != null) h.setRequestProperty("Authorization", auth);
        if (json != null) {
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/json");
            try (OutputStream o = h.getOutputStream()) { o.write(json.getBytes(StandardCharsets.UTF_8)); }
        }
        int code = h.getResponseCode();
        InputStream in = code >= 400 ? h.getErrorStream() : h.getInputStream();
        if (code >= 400 && url.contains("trakt")) throw new Exception("http " + code);
        String body = in == null ? "" : new String(readAll(in), StandardCharsets.UTF_8);
        h.disconnect();
        return body;
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        for (int n; (n = in.read(b)) > 0; ) o.write(b, 0, n);
        in.close();
        return o.toByteArray();
    }

    private static long iso(String s) {
        if (s == null || s.isEmpty()) return 0;
        String[] fmts = {"yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'"};
        for (String f : fmts) {
            try { SimpleDateFormat d = new SimpleDateFormat(f, Locale.US); d.setTimeZone(TimeZone.getTimeZone("UTC")); return d.parse(s).getTime(); }
            catch (Exception ignored) { }
        }
        return 0;
    }

    // ---------- posters: small, cached in memory and on disk ----------
    private static final LruCache<String, Bitmap> mem = new LruCache<String, Bitmap>(6 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Bitmap b) { return b.getByteCount(); }
    };

    /** Loads a poster scaled down to about w pixels wide; call from a background thread. */
    static Bitmap image(Context c, String url, int w) {
        if (url == null || url.isEmpty()) return null;
        Bitmap hit = mem.get(url);
        if (hit != null) return hit;
        File f = new File(c.getCacheDir(), "img_" + Integer.toHexString(url.hashCode()));
        try {
            if (!f.exists()) {
                HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
                h.setConnectTimeout(8000); h.setReadTimeout(12000);
                h.setRequestProperty("User-Agent", "RAFAEL-TV/1.0");
                byte[] b = readAll(h.getInputStream());
                try (FileOutputStream o = new FileOutputStream(f)) { o.write(b); }
            }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getPath(), o);
            int s = 1;
            while (o.outWidth / (s * 2) >= w) s *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = s;
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap b = BitmapFactory.decodeFile(f.getPath(), o);
            if (b != null) mem.put(url, b);
            return b;
        } catch (Exception e) { return null; }
    }
}
