package dev.gazyava.visuals;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.Preferences;
public final class ModuleManager {
 private static final Map<String,Boolean> STATES=new ConcurrentHashMap<>();
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/modules");
 private static final String[] MODULES={"HUDArmor","HUDCooldowns","HUDCoordinates","HUDEffects","HUDInventory","HUDIsland","HUDKeyBinds","HUDKeyStrokes","HUDTarget","TargetESP","HUDTotems","FPSCounter","CPSCounter","Keystrokes","FullBright","Weather","Trails","HUDCompass","HUDSpeed","HUDDirection"};
 private static final String[] DEFAULTS={};
 static {
  boolean resetDefaults = !PREFS.getBoolean("defaults_reset_v2", false);
  for(String module:MODULES){
   boolean defaultValue=false;
   for(String enabled:DEFAULTS) if(enabled.equals(module)) defaultValue=true;
   boolean value=resetDefaults ? false : PREFS.getBoolean(module,defaultValue);
   STATES.put(module,value);
   if(resetDefaults || PREFS.get(module,null)==null) PREFS.putBoolean(module,defaultValue);
  }
  if(resetDefaults) PREFS.putBoolean("defaults_reset_v2", true);
 }
 private ModuleManager(){}
 public static boolean isEnabled(String name){return STATES.getOrDefault(name,false);}
 public static void setEnabled(String name,boolean value){STATES.put(name,value);PREFS.putBoolean(name,value);}
 public static void setDefault(String name,boolean value){STATES.putIfAbsent(name,value);}
 public static boolean toggle(String name){boolean value=!isEnabled(name);setEnabled(name,value);return value;}
}