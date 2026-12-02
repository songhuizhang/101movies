package dev.movies101.tv;

import android.webkit.JavascriptInterface;

/**
 * Page hook for the TV shell. The site already moves focus with arrow keys;
 * this only reports when a text field is focused so the remote can type.
 */
public final class TvBridge {
    private final MainActivity activity;

    public TvBridge(MainActivity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public void setTyping(boolean typing) {
        activity.runOnUiThread(() -> activity.setTypingFromPage(typing));
    }
}
