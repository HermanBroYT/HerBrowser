package com.herbrowser.app;

import java.util.List;
import java.util.Locale;

/** Shared policy helpers for parent-managed site and tab restrictions. */
final class ParentalControl {
    private ParentalControl() {}
    static boolean blocksPrivateTabs(Store store, boolean active) {
        return active && store != null && "1".equals(store.getStr("pc_blk_priv", "0"));
    }
    static boolean isHostBlocked(Store store, String host, boolean active) {
        if (store == null || host == null || host.trim().isEmpty() || !active) return false;
        String normalized = host.toLowerCase(Locale.ROOT);
        List<String[]> entries = store.list("pc_sites");
        for (String[] entry : entries) {
            if (entry.length == 0 || entry[0] == null) continue;
            String blocked = entry[0].trim().toLowerCase(Locale.ROOT);
            if (blocked.startsWith("www.")) blocked = blocked.substring(4);
            if (!blocked.isEmpty() && (normalized.equals(blocked) || normalized.endsWith("." + blocked))) return true;
        }
        return false;
    }
}
