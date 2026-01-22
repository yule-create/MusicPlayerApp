package com.juns.musicplayer.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class
StorageUtil {
    private static final String STORAGE = "com.yourname.musicplayer.STORAGE";
    private SharedPreferences preferences;

    public StorageUtil(Context context) {
        preferences = context.getSharedPreferences(STORAGE, Context.MODE_PRIVATE);
    }

    public void storeAudioIndex(int index) {
        preferences.edit().putInt("audioIndex", index).apply();
    }

    public int loadAudioIndex() {
        return preferences.getInt("audioIndex", -1);
    }

    public void storePlaybackPosition(long position) {
        preferences.edit().putLong("playbackPosition", position).apply();
    }

    public long loadPlaybackPosition() {
        return preferences.getLong("playbackPosition", 0);
    }

    public void storeRepeatMode(int mode) {
        preferences.edit().putInt("repeatMode", mode).apply();
    }

    public int loadRepeatMode() {
        return preferences.getInt("repeatMode", 0);
    }

    public void storeShuffleMode(boolean shuffle) {
        preferences.edit().putBoolean("shuffleMode", shuffle).apply();
    }

    public boolean loadShuffleMode() {
        return preferences.getBoolean("shuffleMode", false);
    }
}