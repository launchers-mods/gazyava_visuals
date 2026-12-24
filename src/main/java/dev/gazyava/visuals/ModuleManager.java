package dev.gazyava.visuals;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ModuleManager {
    private static final Map<String, Boolean> STATES = new ConcurrentHashMap<>();

    static {
        String[] modules = {"ChatTime","GPSArrow","HUDArmor","HUDCooldowns","HUDCoordinates","HUDEffects","HUDFriends","HUDInventory","HUDIsland","HUDKeyBinds","HUDKeyStrokes","HUDTarget","HUDTotems","FPSCounter","CPSCounter","Keystrokes","FullBright","Weather","SmoothButtons","SmoothChat","SmoothContainers"};
        for (String module : modules) STATES.put(module, false);
        for (String module : new String[]{"HUDArmor","HUDCoordinates","HUDEffects","HUDIsland","HUDKeyBinds","FPSCounter","SmoothButtons","SmoothChat","SmoothContainers"}) STATES.put(module, true);
    }

    private ModuleManager() {}
    public static boolean isEnabled(String name) { return STATES.getOrDefault(name, false); }
    public static void setEnabled(String name, boolean value) { STATES.put(name, value); }
    public static void setDefault(String name, boolean value) { STATES.putIfAbsent(name, value); }
    public static boolean toggle(String name) {
        boolean value = !isEnabled(name);
        setEnabled(name, value);
        return value;
    }
}