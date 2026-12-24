package dev.gazyava.visuals;

import java.util.prefs.Preferences;

public final class FullBrightSettings {
    private static final Preferences PREFS = Preferences.userRoot().node("gazyava_visuals/settings");
    private static volatile int intensity = Math.max(0, Math.min(100, PREFS.getInt("fullbright_intensity", 100)));

    private FullBrightSettings() {}
    public static int getIntensity() { return intensity; }
    public static void setIntensity(int value) {
        intensity = Math.max(0, Math.min(100, value));
        PREFS.putInt("fullbright_intensity", intensity);
    }
    public static void cycle() { setIntensity(intensity >= 100 ? 25 : intensity + 25); }
}