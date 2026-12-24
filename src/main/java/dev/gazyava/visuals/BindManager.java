package dev.gazyava.visuals;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.prefs.Preferences;
import org.lwjgl.glfw.GLFW;

public final class BindManager {
 private static final Map<String,Integer> BINDS=new ConcurrentHashMap<>();
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/binds");
 private static volatile String waiting=null;
 private BindManager(){
 }
 public static void begin(String module){waiting=module;}
 public static boolean isWaiting(){return waiting!=null;}
 public static String waitingFor(){return waiting;}
 public static void set(String module,int key){
  if(key==0){BINDS.remove(module);PREFS.remove(module);}
  else{BINDS.put(module,key);PREFS.putInt(module,key);}
  waiting=null;
 }
 public static int get(String module){return BINDS.computeIfAbsent(module,k->PREFS.getInt(k,0));}
 public static void cancel(){waiting=null;}
 public static String keyName(int key){
  if(key==0)return "—";
  if(key==GLFW.GLFW_KEY_SPACE)return "SPACE";
  if(key==GLFW.GLFW_KEY_LEFT_SHIFT)return "L-SHIFT";
  if(key==GLFW.GLFW_KEY_RIGHT_SHIFT)return "R-SHIFT";
  if(key==GLFW.GLFW_KEY_LEFT_CONTROL)return "L-CTRL";
  if(key==GLFW.GLFW_KEY_RIGHT_CONTROL)return "R-CTRL";
  if(key==GLFW.GLFW_KEY_LEFT_ALT)return "L-ALT";
  if(key==GLFW.GLFW_KEY_RIGHT_ALT)return "R-ALT";
  String name=GLFW.glfwGetKeyName(key,0);
  return name==null?"KEY "+key:name.toUpperCase();
 }
}