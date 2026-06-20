package com.example;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.Locale;

public class TTSManager {
    private static final String TAG = "TTSManager";
    private TextToSpeech tts;
    private boolean isInitialized = false;
    private float pitch = 1.0f;
    private float speed = 1.0f;
    private Runnable onDoneCallback;

    public TTSManager(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e(TAG, "TTS Language is not supported.");
                } else {
                    isInitialized = true;
                    applySettings();
                }
            } else {
                Log.e(TAG, "TTS Initialization failed.");
            }
        });

        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {}

            @Override
            public void onDone(String utteranceId) {
                if (onDoneCallback != null) {
                    onDoneCallback.run();
                }
            }

            @Override
            public void onError(String utteranceId) {
                if (onDoneCallback != null) {
                    onDoneCallback.run();
                }
            }
        });
    }

    public void setVoiceParams(float pitch, float speed) {
        this.pitch = pitch;
        this.speed = speed;
        applySettings();
    }

    private void applySettings() {
        if (tts != null && isInitialized) {
            tts.setPitch(pitch);
            tts.setSpeechRate(speed);
        }
    }

    public void speak(String text, Runnable onDone) {
        if (!isInitialized || tts == null) {
            if (onDone != null) onDone.run();
            return;
        }
        this.onDoneCallback = onDone;
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ASTRA_UTTERANCE");
    }

    public void stop() {
        if (tts != null) {
            tts.stop();
        }
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
