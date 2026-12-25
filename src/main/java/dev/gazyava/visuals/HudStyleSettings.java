package dev.gazyava.visuals;

import java.util.prefs.Preferences;

/** Per-HUD-element settings, stored independently for every module. */
public final class HudStyleSettings {
    private static final Preferences PREFS = Preferences.userRoot().node("gazyava_visuals/hud_elements");
    private HudStyleSettings() {}

    public static int scale(String module) {
        return clamp(PREFS.getInt(module + ".scale", 100), 50, 150);
    }

    public static int opacity(String module) {
        return clamp(PREFS.getInt(module + ".opacity", 100), 20, 100);
    }

    public static void changeScale(String module, int amount) {
        PREFS.putInt(module + ".scale", clamp(scale(module) + amount, 50, 150));
    }

    public static void changeOpacity(String module, int amount) {
        PREFS.putInt(module + ".opacity", clamp(opacity(module) + amount, 20, 100));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int panelColor(String module, int alpha) {
        int adjustedAlpha = clamp(alpha * opacity(module) / 100, 0, 255);
        return (adjustedAlpha << 24) | 0x0B1020;
    }
}
