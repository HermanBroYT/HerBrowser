package com.herbrowser.app;

import android.net.Uri;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Lightweight request-host filter. It blocks common ad/track request hosts only. */
final class AdBlockManager {
    private static final Set<String> HOSTS = new HashSet<String>(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com",
            "adservice.google.com", "pagead2.googlesyndication.com",
            "adnxs.com", "adsrvr.org", "adform.net", "taboola.com",
            "outbrain.com", "criteo.com", "scorecardresearch.com",
            "zedo.com", "popads.net", "popcash.net", "adsterra.com",
            "imasdk.googleapis.com"));
    private AdBlockManager() {}

    static boolean isEnabled(Store store) {
        return store != null && "1".equals(store.getStr("adblock_enabled", "1"));
    }

    static void setEnabled(Store store, boolean enabled) {
        if (store != null) store.setStr("adblock_enabled", enabled ? "1" : "0");
    }

    static boolean shouldBlock(Store store, String url) {
        if (!isEnabled(store) || url == null) return false;
        String host;
        try { host = Uri.parse(url).getHost(); } catch (Exception e) { return false; }
        if (host == null) return false;
        host = host.toLowerCase(Locale.ROOT);
        for (String domain : HOSTS) {
            if (host.equals(domain) || host.endsWith("." + domain)) return true;
        }
        return false;
    }
}
