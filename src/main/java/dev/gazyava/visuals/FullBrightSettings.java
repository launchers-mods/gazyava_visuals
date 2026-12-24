package dev.gazyava.visuals;

public final class FullBrightSettings {
    private static volatile int intensity = 100;
    private FullBrightSettings() {}
    public static int getIntensity() { return intensity; }
    public static void setIntensity(int value) { intensity = Math.max(0, Math.min(100, value)); }
    public static void cycle() { setIntensity(intensity >= 100 ? 25 : intensity + 25); }
}