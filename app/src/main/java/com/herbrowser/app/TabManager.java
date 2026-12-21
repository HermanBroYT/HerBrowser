package com.herbrowser.app;

import java.util.List;

/** Shared tab-policy helpers. WebView lifecycle remains in MainActivity. */
final class TabManager {
    static final int MAX_TABS = 20;
    private TabManager() {}
    static boolean canCreate(List<Base.Tab> tabs) { return tabs != null && tabs.size() < MAX_TABS; }
    static int safeSelectedIndex(int requested, int count) {
        return count <= 0 ? 0 : Math.max(0, Math.min(requested, count - 1));
    }
    static int countPrivate(List<Base.Tab> tabs) {
        int count = 0;
        if (tabs != null) for (Base.Tab tab : tabs) if (tab != null && tab.priv) count++;
        return count;
    }
}
