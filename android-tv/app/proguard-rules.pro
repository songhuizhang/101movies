# Release builds do not minify. Kept so a later shrink pass still preserves the JS bridge.
-keepclassmembers class dev.movies101.tv.TvBridge {
    @android.webkit.JavascriptInterface <methods>;
}
