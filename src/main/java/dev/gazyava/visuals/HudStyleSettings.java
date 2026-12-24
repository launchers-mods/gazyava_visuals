package dev.gazyava.visuals;
import java.util.prefs.Preferences;
public final class HudStyleSettings {
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/hud_style");
 private static int scale=clamp(PREFS.getInt("scale",100),75,150);
 private static int opacity=clamp(PREFS.getInt("opacity",88),20,100);
 private static int color=PREFS.getInt("color",0x9B4DFF);
 private HudStyleSettings(){}
 private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
 public static int scale(){return scale;} public static int opacity(){return opacity;} public static int color(){return color;}
 public static void changeScale(int amount){scale=clamp(scale+amount,75,150);PREFS.putInt("scale",scale);}
 public static void changeOpacity(int amount){opacity=clamp(opacity+amount,20,100);PREFS.putInt("opacity",opacity);}
 public static void cycleColor(){color=color==0x9B4DFF?0x39B8FF:color==0x39B8FF?0x42D69A:0x9B4DFF;PREFS.putInt("color",color);}
 public static int argb(int alpha){return (clamp(alpha*opacity/100,0,255)<<24)|(color&0xFFFFFF);}
}