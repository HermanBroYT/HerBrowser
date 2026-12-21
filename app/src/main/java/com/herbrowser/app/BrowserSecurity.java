package com.herbrowser.app;

import android.net.Uri;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.util.Locale;

/** Central WebView and URL safety policy used by HerBrowser. */
final class BrowserSecurity {
    private BrowserSecurity() {}
    static void configure(WebView web, WebSettings settings) {
        if (web == null || settings == null) return;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            try { settings.setSafeBrowsingEnabled(true); } catch (Exception ignored) {}
        }
        WebView.setWebContentsDebuggingEnabled(false);
    }
    static String host(String url) {
        if (url == null) return "";
        try { String host = Uri.parse(url).getHost(); return host == null ? "" : host.toLowerCase(Locale.ROOT); }
        catch (Exception ignored) { return ""; }
    }
    static boolean isHttp(String url) { return url != null && url.regionMatches(true, 0, "http://", 0, 7); }
    static boolean isHttps(String url) { return url != null && url.regionMatches(true, 0, "https://", 0, 8); }
    static boolean isWebUrl(String url) { return isHttp(url) || isHttps(url); }
}
