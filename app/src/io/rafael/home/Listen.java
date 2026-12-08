package io.rafael.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.util.ArrayList;

/**
 * Rafael's own listening, on the home screen only: Google's speech recognizer on the TV does the hearing,
 * we get the live voice level (for the core's pulse), partial words and the final sentence.
 */
final class Listen implements RecognitionListener {
    interface Callback {
        void onListening();
        void onPartial(String text);
        void onHeard(String text);
        void onFailed(String why);
    }

    private final Context ctx;
    private final Callback cb;
    private SpeechRecognizer sr;
    private volatile float level = -1f;
    private boolean active;

    Listen(Context c, Callback cb) { ctx = c; this.cb = cb; }

    static boolean available(Context c) { return SpeechRecognizer.isRecognitionAvailable(c); }

    boolean active() { return active; }

    /** Your voice level while listening (0..1), else -1. */
    float level() { return active ? Math.max(0f, level) : -1f; }

    void start() {
        stop();
        try {
            sr = SpeechRecognizer.createSpeechRecognizer(ctx);
            sr.setRecognitionListener(this);
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.getPackageName());
            active = true; level = 0f;
            sr.startListening(i);
        } catch (Exception e) {
            active = false;
            cb.onFailed("Speech recognition is not available.");
        }
    }

    void stop() {
        active = false; level = -1f;
        if (sr != null) { try { sr.cancel(); sr.destroy(); } catch (Exception ignored) { } sr = null; }
    }

    @Override public void onReadyForSpeech(Bundle b) { cb.onListening(); }
    @Override public void onBeginningOfSpeech() { }
    @Override public void onRmsChanged(float db) { level = Math.max(0f, Math.min(1f, (db + 2f) / 12f)); }
    @Override public void onBufferReceived(byte[] b) { }
    @Override public void onEndOfSpeech() { level = 0.1f; }
    @Override public void onEvent(int t, Bundle b) { }

    @Override public void onPartialResults(Bundle b) {
        String s = first(b);
        if (s != null && !s.isEmpty()) cb.onPartial(s);
    }

    @Override public void onResults(Bundle b) {
        String s = first(b);
        stop();
        if (s == null || s.trim().isEmpty()) cb.onFailed("I didn't catch that.");
        else cb.onHeard(s.trim());
    }

    @Override public void onError(int err) {
        stop();
        switch (err) {
            case SpeechRecognizer.ERROR_NO_MATCH:
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: cb.onFailed("I didn't catch that."); break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: cb.onFailed("Microphone permission is missing."); break;
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT: cb.onFailed("No network for speech recognition."); break;
            case SpeechRecognizer.ERROR_AUDIO: cb.onFailed("The microphone did not respond."); break;
            default: cb.onFailed("Listening stopped (error " + err + ").");
        }
    }

    private static String first(Bundle b) {
        ArrayList<String> r = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        return r == null || r.isEmpty() ? null : r.get(0);
    }
}
