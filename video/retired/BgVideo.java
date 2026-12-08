package io.rafael.home;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.InputStream;

/** The looping background: assets/bg.mp4 (hardware decoded, muted), with assets/bg.jpg shown until it plays or when motion is off. */
final class BgVideo extends FrameLayout implements SurfaceHolder.Callback {
    private final SurfaceView surface;
    private final ImageView still;
    private MediaPlayer mp;
    private boolean wantPlay, hasSurface;

    BgVideo(Context c) {
        super(c);
        surface = new SurfaceView(c);
        surface.getHolder().addCallback(this);
        addView(surface, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        still = new ImageView(c);
        still.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try (InputStream in = c.getAssets().open("bg.jpg")) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            still.setImageBitmap(BitmapFactory.decodeStream(in, null, o));
        } catch (Exception ignored) { }
        addView(still, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    void play(boolean motion) {
        wantPlay = motion;
        if (!motion) { stop(); still.setVisibility(View.VISIBLE); surface.setVisibility(View.GONE); return; }
        surface.setVisibility(View.VISIBLE);
        if (hasSurface) start();
    }

    private void start() {
        if (mp != null) return;
        try (AssetFileDescriptor fd = getContext().getAssets().openFd("bg.mp4")) {
            mp = new MediaPlayer();
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            mp.setDisplay(surface.getHolder());
            mp.setLooping(true);
            mp.setVolume(0f, 0f);
            mp.setOnInfoListener((m, what, extra) -> {
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) still.animate().alpha(0f).setDuration(400)
                        .withEndAction(() -> still.setVisibility(View.GONE)).start();
                return false;
            });
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.setOnErrorListener((m, w, e) -> { stop(); still.setAlpha(1f); still.setVisibility(View.VISIBLE); return true; });
            mp.prepareAsync();
        } catch (Exception e) {
            stop();
        }
    }

    void stop() {
        if (mp != null) { try { mp.release(); } catch (Exception ignored) { } mp = null; }
        still.setAlpha(1f);
        still.setVisibility(View.VISIBLE);
    }

    @Override public void surfaceCreated(SurfaceHolder h) { hasSurface = true; if (wantPlay) start(); }
    @Override public void surfaceChanged(SurfaceHolder h, int f, int w, int ht) { }
    @Override public void surfaceDestroyed(SurfaceHolder h) { hasSurface = false; stop(); }
}
