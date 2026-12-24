package dev.gazyava.visuals;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
public final class BindManager {
 private static final Map<String,Integer> BINDS=new ConcurrentHashMap<>();
 private static volatile String waiting=null;
 private BindManager(){}
 public static void begin(String module){waiting=module;}
 public static boolean isWaiting(){return waiting!=null;}
 public static String waitingFor(){return waiting;}
 public static void set(String module,int key){if(key==0)BINDS.remove(module);else BINDS.put(module,key);waiting=null;}
 public static int get(String module){return BINDS.getOrDefault(module,0);}
 public static void cancel(){waiting=null;}
 public static String keyName(int key){return key==0?"—":org.lwjgl.glfw.GLFW.glfwGetKeyName(key,0)!=null?org.lwjgl.glfw.GLFW.glfwGetKeyName(key,0).toUpperCase():org.lwjgl.glfw.GLFW.glfwGetKeyName(key,0)==null?org.lwjgl.glfw.GLFW.glfwGetKeyName(key,0):"KEY "+key;}
}