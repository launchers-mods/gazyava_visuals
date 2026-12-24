package dev.gazyava.visuals;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public final class ModuleManager {
 private static final Map<String,Boolean> STATES=new ConcurrentHashMap<>();
 private ModuleManager(){}
 public static boolean isEnabled(String name){return STATES.getOrDefault(name,false);}
 public static void setEnabled(String name,boolean value){STATES.put(name,value);}
 public static void setDefault(String name,boolean value){STATES.putIfAbsent(name,value);}
 public static boolean toggle(String name){boolean value=!isEnabled(name);setEnabled(name,value);return value;}
}