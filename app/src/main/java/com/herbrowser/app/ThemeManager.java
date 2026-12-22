package com.herbrowser.app;

/** Named appearance presets; values are stored through the existing Store. */
final class ThemeManager {
    static final class Preset {
        final String id, title, mode; final int accent, background;
        Preset(String id, String title, String mode, int accent, int background) {
            this.id=id; this.title=title; this.mode=mode; this.accent=accent; this.background=background;
        }
    }
    static final Preset[] PRESETS = {
        new Preset("lavender_glass", "Lavender Glass", "light", 0xFF9270D8, 0xFFF5F1FC),
        new Preset("minimal_white", "Minimal White", "light", 0xFF555B66, 0xFFF8F9FB),
        new Preset("dark_neon", "Dark Neon", "dark", 0xFF9B7BFF, 0xFF15131D),
        new Preset("sky_glass", "Sky Glass", "light", 0xFF168FD2, 0xFFEAF7FF)
    };
    private ThemeManager() {}
    static Preset find(String id) {
        if (id == null) return null;
        for (Preset preset : PRESETS) if (id.equals(preset.id)) return preset;
        return null;
    }
    static void apply(Store store, Preset preset) {
        if (store == null || preset == null) return;
        store.setStr("theme", preset.mode);
        store.setStr("c_accent", String.valueOf(preset.accent));
        store.setStr("c_bg", String.valueOf(preset.background));
        store.setStr("theme_preset", preset.id);
    }
}
