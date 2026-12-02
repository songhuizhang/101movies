package dev.movies101.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

public final class ServerPrefs {
    private static final String PREFS = "movies_tv";
    private static final String KEY_URL = "start_url";
    private static final String KEY_HINT = "hint_shown";

    private ServerPrefs() {}

    public static String defaultUrl() {
        return BuildConfig.DEFAULT_START_URL;
    }

    public static String getUrl(Context context) {
        String stored = prefs(context).getString(KEY_URL, defaultUrl());
        String normalized = normalize(stored == null ? "" : stored);
        return normalized == null ? defaultUrl() : normalized;
    }

    public static void setUrl(Context context, String url) {
        prefs(context).edit().putString(KEY_URL, url).apply();
    }

    public static boolean consumeFirstHint(Context context) {
        SharedPreferences preferences = prefs(context);
        if (preferences.getBoolean(KEY_HINT, false)) {
            return false;
        }
        preferences.edit().putBoolean(KEY_HINT, true).apply();
        return true;
    }

    /**
     * Returns a loadable http(s) URL, or null when the text cannot be used.
     * Bare IP addresses and localhost default to http so a home server works
     * without typing the scheme on a remote.
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        if (!value.contains("://")) {
            boolean local = value.startsWith("localhost")
                    || value.startsWith("127.")
                    || value.matches("\\d{1,3}(\\.\\d{1,3}){3}.*");
            value = (local ? "http://" : "https://") + value;
        }
        Uri uri;
        try {
            uri = Uri.parse(value);
        } catch (RuntimeException exception) {
            return null;
        }
        String scheme = uri.getScheme();
        if (scheme == null) {
            return null;
        }
        if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
            return null;
        }
        if (uri.getHost() == null || uri.getHost().isEmpty()) {
            return null;
        }
        return value;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
