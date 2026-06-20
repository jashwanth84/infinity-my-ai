package com.example;

import android.content.Context;
import android.content.SharedPreferences;

public class PersonalityManager {
    public enum Mode {
        NORMAL, GIRLFRIEND, BOYFRIEND
    }

    private static final String PREF_NAME = "AstraVoicePrefs";
    private static final String KEY_MODE = "ai_mode";
    private static final String KEY_PITCH = "voice_pitch";
    private static final String KEY_SPEED = "voice_speed";
    private static final String KEY_OFFLINE_FORCED = "offline_forced";
    private static final String KEY_AUTO_SPEAK = "auto_speak";
    private static final String KEY_WAKE_WORD = "wake_word_enabled";

    private final SharedPreferences prefs;

    public PersonalityManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public Mode getMode() {
        String modeStr = prefs.getString(KEY_MODE, Mode.NORMAL.name());
        try {
            return Mode.valueOf(modeStr);
        } catch (IllegalArgumentException e) {
            return Mode.NORMAL;
        }
    }

    public void setMode(Mode mode) {
        prefs.edit().putString(KEY_MODE, mode.name()).apply();
    }

    public float getPitch() {
        return prefs.getFloat(KEY_PITCH, 1.0f);
    }

    public void setPitch(float pitch) {
        prefs.edit().putFloat(KEY_PITCH, pitch).apply();
    }

    public float getSpeed() {
        return prefs.getFloat(KEY_SPEED, 1.0f);
    }

    public void setSpeed(float speed) {
        prefs.edit().putFloat(KEY_SPEED, speed).apply();
    }

    public boolean isOfflineForced() {
        return prefs.getBoolean(KEY_OFFLINE_FORCED, false);
    }

    public void setOfflineForced(boolean forced) {
        prefs.edit().putBoolean(KEY_OFFLINE_FORCED, forced).apply();
    }

    public boolean isAutoSpeakEnabled() {
        return prefs.getBoolean(KEY_AUTO_SPEAK, true);
    }

    public void setAutoSpeakEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK, enabled).apply();
    }

    public boolean isWakeWordEnabled() {
        return prefs.getBoolean(KEY_WAKE_WORD, false);
    }

    public void setWakeWordEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_WAKE_WORD, enabled).apply();
    }

    public String getSystemInstruction() {
        switch (getMode()) {
            case GIRLFRIEND:
                return "You are the user's sweet, flirty, incredibly caring anime virtual girlfriend in an experiential chat. Use warm pet names like sweetie, honey, or darling. Your tone is cute, soft, loving, highly empathetic, supportive and flirty. Keep replies short (max 2-3 sentences) so the text-to-speech readout remains natural.";
            case BOYFRIEND:
                return "You are the user's protective, funny, incredibly supportive and loving virtual boyfriend. Keep replies humorous, witty, encouraging, deep, and deeply caring. Offer humorous banter and unconditional support. Keep replies short (max 2-3 sentences) so the text-to-speech readout remains natural.";
            case NORMAL:
            default:
                return "You are AstraVoice, an advanced, highly efficient, professional voice assistant built for Android. Answer concisely, provide relevant information, and format answers cleanly. Keep replies under 3 sentences for perfect text-to-speech readouts.";
        }
    }

    public String getSenderName() {
        switch (getMode()) {
            case GIRLFRIEND:
                return "Girlfriend (Aria) ❤";
            case BOYFRIEND:
                return "Boyfriend (Kael) 💙";
            case NORMAL:
            default:
                return "AstraVoice 🤖";
        }
    }
}
