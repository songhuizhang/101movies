package dev.movies101.tv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Full-screen shell for a Xiaomi TV (Android TV). The site already handles
 * remote arrow keys; this activity forwards the D-pad into the page and keeps
 * Back, playback, and a configurable server address working on a television.
 */
public class MainActivity extends Activity {
    private static final int REQ_SETTINGS = 1;
    private static final String TAG = "101MoviesTV";
    private static final String BRIDGE_JS = ""
            + "(function(){"
            + "if(!document.documentElement)return;"
            + "if(window.__moviesTvBound)return;"
            + "window.__moviesTvBound=true;"
            + "document.documentElement.classList.add('android-tv');"
            + "document.documentElement.classList.add('no-focus-visible');"
            + "if(!document.getElementById('android-tv-focus')){"
            + "var focusStyle=document.createElement('style');"
            + "focusStyle.id='android-tv-focus';"
            + "focusStyle.textContent='html.android-tv button:focus,html.android-tv a:focus,html.android-tv [tabindex=\"0\"]:focus{outline:3px solid #fff !important;outline-offset:3px !important;}';"
            + "(document.head||document.documentElement).appendChild(focusStyle);"
            + "}"
            + "if(!document.getElementById('android-tv-chrome')){"
            + "var chromeStyle=document.createElement('style');"
            + "chromeStyle.id='android-tv-chrome';"
            + "chromeStyle.textContent='.player-page.is-tv-chrome-hidden .back-btn-wrap,.player-page.is-tv-chrome-hidden .player-bottom-bar{display:none !important;}'"
            + "+'html.android-tv .player-video-wrap{margin-top:0 !important;}'"
            + "+'html.android-tv .player-video{display:block !important;margin-left:auto !important;margin-right:auto !important;object-fit:contain !important;object-position:center center !important;}';"
            + "(document.head||document.documentElement).appendChild(chromeStyle);"
            + "}"
            + "function tvPlaying(){return !!document.querySelector('.player-video-wrap video');}"
            + "function tvApplyChrome(){"
            + "var page=document.querySelector('.player-page');"
            + "if(!page)return;"
            + "if(!tvPlaying())page.classList.remove('is-tv-chrome-hidden');"
            + "else page.classList.toggle('is-tv-chrome-hidden',!window.__tvChromeOpen);"
            + "if(window.requestAnimationFrame)requestAnimationFrame(tvFitVideo);else tvFitVideo();"
            + "}"
            + "function tvSyncChrome(){"
            + "if(typeof window.__moviesTvPageMenu==='function')return;"
            + "var video=document.querySelector('.player-video-wrap video');"
            + "var key=video?(video.currentSrc||video.src||'playing'):'';"
            + "if(key!==window.__tvVideoKey){window.__tvVideoKey=key;window.__tvChromeOpen=false;}"
            + "tvApplyChrome();"
            + "}"
            + "function tvHideChrome(){window.__tvChromeOpen=false;tvApplyChrome();var active=document.activeElement;if(active&&active.blur&&active!==document.body)active.blur();}"
            + "function tvShowChrome(){"
            + "window.__tvChromeOpen=true;tvApplyChrome();"
            + "var btn=document.querySelector('.server-pill.is-selected,.server-pill,.episodes-trigger-btn,.back-btn');"
            + "if(btn&&btn.focus)btn.focus();"
            + "}"
            + "function tvFitVideo(){"
            + "var wrap=document.querySelector('.player-video-wrap');"
            + "var video=wrap&&wrap.querySelector('video');"
            + "if(!wrap||!video)return;"
            + "if(!video.__tvFitBound){"
            + "video.__tvFitBound=true;"
            + "video.addEventListener('loadedmetadata',tvFitVideo);"
            + "video.addEventListener('resize',tvFitVideo);"
            + "}"
            + "var vw=video.videoWidth,vh=video.videoHeight,cw=wrap.clientWidth,ch=wrap.clientHeight;"
            + "if(!vw||!vh||cw<2||ch<2)return;"
            + "var scale=Math.min(cw/vw,ch/vh);"
            + "var w=Math.max(1,Math.floor(vw*scale));"
            + "var h=Math.max(1,Math.floor(vh*scale));"
            + "video.style.width=w+'px';"
            + "video.style.height=h+'px';"
            + "video.style.marginTop=Math.max(0,Math.floor((ch-h)/2))+'px';"
            + "}"
            + "window.addEventListener('resize',tvFitVideo);"
            + "document.addEventListener('fullscreenchange',tvFitVideo);"
            + "document.addEventListener('webkitfullscreenchange',tvFitVideo);"
            + "window.__moviesTvMenu=function(){"
            + "if(typeof window.__moviesTvPageMenu==='function')return !!window.__moviesTvPageMenu();"
            + "if(!tvPlaying())return false;"
            + "if(window.__tvChromeOpen)tvHideChrome();else tvShowChrome();"
            + "return true;"
            + "};"
            + "function tvVisible(el){"
            + "if(!el||el===document.body||el===document.documentElement||el.tagName==='VIDEO')return false;"
            + "var r=el.getBoundingClientRect();"
            + "if(r.width<2||r.height<2)return false;"
            + "var s=window.getComputedStyle(el);"
            + "return s.display!=='none'&&s.visibility!=='hidden'&&s.pointerEvents!=='none'&&s.opacity!=='0';"
            + "}"
            + "function tvPick(){"
            + "var pop=document.querySelector('.modal-backdrop button,.episodes-popover button,.episodes-popover [tabindex=\"0\"]');"
            + "if(pop&&tvVisible(pop))return pop;"
            + "var list=document.querySelectorAll('.server-pill,.resume-pill,.episodes-trigger-btn,.pctrl-play-btn,.pctrl-center-play,.back-btn');"
            + "for(var i=0;i<list.length;i++)if(tvVisible(list[i]))return list[i];"
            + "return null;"
            + "}"
            + "function tvRescue(){"
            + "if((location.pathname||'').indexOf('/player/')!==0)return;"
            + "if(tvVisible(document.activeElement))return;"
            + "if(document.querySelector('.player-video-wrap video'))return;"
            + "var next=tvPick();"
            + "if(next&&next.focus)next.focus();"
            + "}"
            + "window.addEventListener('keydown',function(e){"
            + "var key=e.key;"
            + "var isArrow=key==='ArrowUp'||key==='ArrowDown'||key==='ArrowLeft'||key==='ArrowRight';"
            + "if(!isArrow)return;"
            + "if((location.pathname||'').indexOf('/player/')!==0)return;"
            + "if(tvVisible(document.activeElement))return;"
            + "if(document.querySelector('.player-video-wrap video')&&(key==='ArrowLeft'||key==='ArrowRight'))return;"
            + "var next=tvPick();"
            + "if(!next||!next.focus)return;"
            + "e.preventDefault();"
            + "e.stopImmediatePropagation();"
            + "next.focus();"
            + "},true);"
            + "tvRescue();"
            + "tvSyncChrome();"
            + "tvFitVideo();"
            + "if(window.MutationObserver&&document.body){"
            + "new MutationObserver(function(){tvRescue();tvSyncChrome();tvFitVideo();}).observe(document.body,{childList:true,subtree:true});"
            + "}"
            + "function sync(){"
            + "var el=document.activeElement;"
            + "var typing=!!(el&&(el.tagName==='INPUT'||el.tagName==='TEXTAREA'||el.isContentEditable));"
            + "try{MoviesTv.setTyping(typing);}catch(e){}"
            + "}"
            + "document.addEventListener('focusin',sync,true);"
            + "document.addEventListener('focusout',function(){setTimeout(sync,0);},true);"
            + "window.__moviesTvKey=function(key,code,keyCode){"
            + "var ev;"
            + "try{ev=new KeyboardEvent('keydown',{key:key,code:code,bubbles:true,cancelable:true});}"
            + "catch(err){ev=document.createEvent('Event');ev.initEvent('keydown',true,true);}"
            + "try{"
            + "Object.defineProperty(ev,'keyCode',{configurable:true,get:function(){return keyCode;}});"
            + "Object.defineProperty(ev,'which',{configurable:true,get:function(){return keyCode;}});"
            + "Object.defineProperty(ev,'key',{configurable:true,get:function(){return key;}});"
            + "Object.defineProperty(ev,'code',{configurable:true,get:function(){return code;}});"
            + "}catch(e){}"
            + "return window.dispatchEvent(ev)?'pass':'handled';"
            + "};"
            + "window.__moviesTvBack=function(){"
            + "if(typeof window.__moviesTvPageBack==='function'&&window.__moviesTvPageBack())return 'handled';"
            + "if(typeof window.__moviesTvPageMenu!=='function'&&window.__tvChromeOpen){tvHideChrome();return 'handled';}"
            + "function fire(key,code,keyCode){return window.__moviesTvKey(key,code,keyCode)==='pass';}"
            + "if(!fire('XF86Back','Escape',10009))return 'handled';"
            + "if(!fire('Escape','Escape',27))return 'handled';"
            + "if(!fire('GoBack','GoBack',10009))return 'handled';"
            + "var el=document.activeElement;"
            + "if(el&&(el.tagName==='INPUT'||el.tagName==='TEXTAREA'||el.isContentEditable)){el.blur();return 'handled';}"
            + "var fs=document.fullscreenElement||document.webkitFullscreenElement;"
            + "if(fs){var exit=document.exitFullscreen||document.webkitExitFullscreen;"
            + "if(exit){try{exit.call(document);}catch(e){}}return 'handled';}"
            + "return 'unhandled';"
            + "};"
            + "})();";

    private final Handler handler = new Handler(Looper.getMainLooper());

    private FrameLayout webContainer;
    private ProgressBar progress;
    private View errorPanel;
    private TextView errorMessage;
    private TextView retryButton;
    private TextView proceedButton;
    private WebView webView;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private FrameLayout customViewContainer;
    private SslErrorHandler pendingSsl;
    private boolean typing;
    private boolean mainFrameFailed;
    private boolean centerLongPressFired;
    private long lastBackAt;

    private final Runnable centerLongPress = () -> {
        centerLongPressFired = true;
        openSettings();
    };

    void setTypingFromPage(boolean typing) {
        this.typing = typing;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        hideSystemBars();

        webContainer = findViewById(R.id.web_container);
        progress = findViewById(R.id.progress);
        errorPanel = findViewById(R.id.error_panel);
        errorMessage = findViewById(R.id.error_message);
        retryButton = findViewById(R.id.retry);
        proceedButton = findViewById(R.id.proceed_ssl);
        TextView settingsButton = findViewById(R.id.open_settings);

        retryButton.setOnClickListener(view -> loadCurrentUrl());
        settingsButton.setOnClickListener(view -> openSettings());
        proceedButton.setOnClickListener(view -> proceedAfterSslError());

        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
        CookieManager.getInstance().setAcceptCookie(true);

        if (ServerPrefs.consumeFirstHint(this)) {
            Toast.makeText(this, R.string.menu_hint, Toast.LENGTH_LONG).show();
        }
        loadCurrentUrl();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (webView != null) {
            webView.onResume();
            webView.resumeTimers();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) {
            webView.onPause();
        }
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        cancelSsl();
        destroyWebView();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (isBack(code)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                onRemoteBack();
            }
            return true;
        }
        if (errorPanel.getVisibility() == View.VISIBLE || customView != null) {
            return super.dispatchKeyEvent(event);
        }
        if (isMenu(code)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                toggleChromeOrSettings();
            }
            return true;
        }
        if (typing) {
            return super.dispatchKeyEvent(event);
        }
        if (isCenter(code)) {
            return handleCenter(event);
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && injectRemoteKey(code)) {
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private boolean handleCenter(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            centerLongPressFired = false;
            handler.removeCallbacks(centerLongPress);
            handler.postDelayed(centerLongPress, android.view.ViewConfiguration.getLongPressTimeout());
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            handler.removeCallbacks(centerLongPress);
            if (!centerLongPressFired) {
                inject("Select", "Enter", KeyEvent.KEYCODE_ENTER);
            }
            centerLongPressFired = false;
        }
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        onRemoteBack();
    }

    private void onRemoteBack() {
        long now = SystemClock.uptimeMillis();
        if (now - lastBackAt < 250) {
            return;
        }
        lastBackAt = now;
        if (customView != null) {
            hideCustomView();
            return;
        }
        if (errorPanel.getVisibility() == View.VISIBLE) {
            cancelSsl();
            if (webView != null && webView.canGoBack()) {
                hideError();
                webView.goBack();
            } else {
                finish();
            }
            return;
        }
        deliverBackToPage();
    }

    private void deliverBackToPage() {
        if (webView == null) {
            finish();
            return;
        }
        webView.evaluateJavascript(
                "(function(){if(typeof window.__moviesTvBack!=='function')return 'unhandled';return window.__moviesTvBack();})()",
                result -> runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    if (pageHandled(result)) {
                        return;
                    }
                    if (webView != null && webView.canGoBack()) {
                        webView.goBack();
                    } else {
                        finish();
                    }
                }));
    }

    private void toggleChromeOrSettings() {
        if (webView == null) {
            openSettings();
            return;
        }
        webView.evaluateJavascript(
                "(function(){if(typeof window.__moviesTvMenu!=='function')return '0';return window.__moviesTvMenu()?'1':'0';})()",
                result -> runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    if (result == null || !result.contains("\"1\"")) {
                        openSettings();
                    }
                }));
    }

    private void openSettings() {
        handler.removeCallbacks(centerLongPress);
        startActivityForResult(new Intent(this, SettingsActivity.class), REQ_SETTINGS);
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SETTINGS && resultCode == RESULT_OK) {
            loadCurrentUrl();
        }
    }

    private void loadCurrentUrl() {
        if (!ensureWebView()) {
            return;
        }
        cancelSsl();
        mainFrameFailed = false;
        hideError();
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(5);
        webView.loadUrl(ServerPrefs.getUrl(this));
    }

    @SuppressLint("SetJavaScriptEnabled")
    private boolean ensureWebView() {
        if (webView != null) {
            return true;
        }
        try {
            WebView created = new WebView(this);
            created.setBackgroundColor(Color.BLACK);
            created.setOverScrollMode(View.OVER_SCROLL_NEVER);
            created.setVerticalScrollBarEnabled(false);
            created.setHorizontalScrollBarEnabled(false);
            created.setFocusable(true);
            created.setFocusableInTouchMode(true);
            created.setLongClickable(false);
            created.setOnLongClickListener(view -> true);
            created.setHapticFeedbackEnabled(false);
            created.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            });

            WebSettings settings = created.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            settings.setLoadsImagesAutomatically(true);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setSupportMultipleWindows(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            settings.setUserAgentString(settings.getUserAgentString() + " 101MoviesTV/" + BuildConfig.VERSION_NAME);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                settings.setSafeBrowsingEnabled(false);
            }

            CookieManager.getInstance().setAcceptThirdPartyCookies(created, true);
            created.addJavascriptInterface(new TvBridge(this), "MoviesTv");
            created.setWebViewClient(new PageClient());
            created.setWebChromeClient(new PageChrome());

            webContainer.addView(created, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            webView = created;
            webView.requestFocus();
            return true;
        } catch (RuntimeException exception) {
            Log.e(TAG, "WebView unavailable", exception);
            showError(getString(R.string.error_webview), false);
            return false;
        }
    }

    private void destroyWebView() {
        if (webView == null) {
            return;
        }
        hideCustomView();
        webContainer.removeView(webView);
        webView.stopLoading();
        webView.loadUrl("about:blank");
        webView.setWebChromeClient(null);
        webView.setWebViewClient(null);
        webView.destroy();
        webView = null;
    }

    private void installBridge() {
        if (webView == null) {
            return;
        }
        webView.evaluateJavascript(BRIDGE_JS, null);
    }

    private void inject(String key, String code, int keyCode) {
        if (webView == null) {
            return;
        }
        String script = "(function(){if(typeof window.__moviesTvKey!=='function')return 'unhandled';"
                + "return window.__moviesTvKey('" + key + "','" + code + "'," + keyCode + ");})()";
        webView.evaluateJavascript(script, null);
    }

    private void showError(String message, boolean allowProceed) {
        mainFrameFailed = true;
        errorMessage.setText(message);
        proceedButton.setVisibility(allowProceed ? View.VISIBLE : View.GONE);
        errorPanel.setVisibility(View.VISIBLE);
        progress.setVisibility(View.GONE);
        retryButton.requestFocus();
    }

    private void hideError() {
        errorPanel.setVisibility(View.GONE);
        proceedButton.setVisibility(View.GONE);
    }

    private void proceedAfterSslError() {
        if (pendingSsl != null) {
            pendingSsl.proceed();
            pendingSsl = null;
        }
        mainFrameFailed = false;
        hideError();
    }

    private void cancelSsl() {
        if (pendingSsl != null) {
            pendingSsl.cancel();
            pendingSsl = null;
        }
    }

    private void hideCustomView() {
        if (customView == null) {
            return;
        }
        if (customViewContainer != null) {
            ViewGroup parent = (ViewGroup) customViewContainer.getParent();
            if (parent != null) {
                parent.removeView(customViewContainer);
            }
            customViewContainer = null;
        }
        customView = null;
        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            customViewCallback = null;
        }
        if (webView != null) {
            webView.setVisibility(View.VISIBLE);
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
    }

    private static boolean pageHandled(String result) {
        return result != null && result.contains("\"handled\"");
    }

    private static boolean isBack(int code) {
        return code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE;
    }

    private static boolean isMenu(int code) {
        return code == KeyEvent.KEYCODE_MENU
                || code == KeyEvent.KEYCODE_SETTINGS
                || code == KeyEvent.KEYCODE_INFO
                || code == KeyEvent.KEYCODE_TV_CONTENTS_MENU
                || code == KeyEvent.KEYCODE_TV_MEDIA_CONTEXT_MENU;
    }

    private static boolean isCenter(int code) {
        return code == KeyEvent.KEYCODE_DPAD_CENTER
                || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BUTTON_SELECT;
    }

    private boolean injectRemoteKey(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP:
                inject("ArrowUp", "ArrowUp", 38);
                return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                inject("ArrowDown", "ArrowDown", 40);
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                inject("ArrowLeft", "ArrowLeft", 37);
                return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                inject("ArrowRight", "ArrowRight", 39);
                return true;
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                inject("MediaPlayPause", "MediaPlayPause", 10252);
                return true;
            case KeyEvent.KEYCODE_MEDIA_PLAY:
                inject("MediaPlay", "MediaPlay", 415);
                return true;
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                inject("MediaPause", "MediaPause", 19);
                return true;
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                inject("MediaFastForward", "MediaFastForward", 417);
                return true;
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                inject("MediaRewind", "MediaRewind", 412);
                return true;
            case KeyEvent.KEYCODE_SPACE:
                inject(" ", "Space", 32);
                return true;
            default:
                return false;
        }
    }

    private final class PageClient extends WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            mainFrameFailed = false;
            progress.setVisibility(View.VISIBLE);
            installBridge();
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            progress.setVisibility(View.GONE);
            installBridge();
            if (!mainFrameFailed) {
                hideError();
            }
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return blockExternalScheme(request.getUrl());
        }

        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return blockExternalScheme(Uri.parse(url));
        }

        private boolean blockExternalScheme(Uri uri) {
            String scheme = uri.getScheme();
            return scheme == null
                    || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"));
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                showError(getString(R.string.error_offline), false);
            }
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
            if (request.isForMainFrame() && errorResponse.getStatusCode() >= 400) {
                showError(getString(R.string.error_offline), false);
            }
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, android.net.http.SslError error) {
            cancelSsl();
            pendingSsl = handler;
            showError(getString(R.string.error_ssl), true);
        }

    }

    private final class PageChrome extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            progress.setProgress(newProgress);
            progress.setVisibility(newProgress >= 100 || mainFrameFailed ? View.GONE : View.VISIBLE);
            if (newProgress > 10) {
                installBridge();
            }
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (customView != null) {
                callback.onCustomViewHidden();
                return;
            }
            customView = view;
            customViewCallback = callback;
            customViewContainer = new FrameLayout(MainActivity.this);
            customViewContainer.setBackgroundColor(Color.BLACK);
            customViewContainer.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            ((ViewGroup) findViewById(R.id.root)).addView(customViewContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            if (webView != null) {
                webView.setVisibility(View.GONE);
            }
        }

        @Override
        public void onHideCustomView() {
            hideCustomView();
        }

        @Override
        public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
            Log.d(TAG, consoleMessage.message());
            return true;
        }
    }
}
