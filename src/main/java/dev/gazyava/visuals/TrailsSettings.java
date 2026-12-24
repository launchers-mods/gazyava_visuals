package dev.gazyava.visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import java.util.prefs.Preferences;
public final class TrailsSettings {
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/trails");
 private static final String[] NAMES={"End Rod","Enchant","Portal","Flame","Soul Fire","Hearts","Witch","Happy Villager","Critical","Cloud","Notes","Snow"};
 private static final ParticleOptions[] PARTICLES={ParticleTypes.END_ROD,ParticleTypes.ENCHANT,ParticleTypes.PORTAL,ParticleTypes.FLAME,ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.HEART,ParticleTypes.WITCH,ParticleTypes.HAPPY_VILLAGER,ParticleTypes.CRIT,ParticleTypes.CLOUD,ParticleTypes.NOTE,ParticleTypes.SNOWFLAKE};
 private TrailsSettings(){}
 public static int style(){return Math.floorMod(PREFS.getInt("style",0),NAMES.length);}
 public static String displayName(){return NAMES[style()];}
 public static void cycle(){PREFS.putInt("style",(style()+1)%NAMES.length);}
 public static long interval(){return 32L;}
 public static void spawn(Minecraft mc,double x,double y,double z,double dx,double dy,double dz){
  ParticleOptions particle=PARTICLES[style()];
  mc.level.addParticle(particle,x,y+0.12,z,-dx*0.45,Math.max(-0.02,Math.min(0.02,-dy*0.15)),-dz*0.45);
  if(style()==5||style()==6||style()==7||style()==10) mc.level.addParticle(particle,x+(Math.random()-.5)*.22,y+.25,z+(Math.random()-.5)*.22,0,.025,0);
 }
}
