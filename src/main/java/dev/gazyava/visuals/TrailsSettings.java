package dev.gazyava.visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import java.util.prefs.Preferences;

public final class TrailsSettings {
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/trails");
 private static final String[] NAMES={
  "End Rod","Enchant","Portal","Flame","Soul Fire","Hearts","Witch","Happy Villager","Critical","Cloud","Notes","Snow",
  "Purple Comet","Double Helix","Orbit","Footsteps","Magic Burst","Soul Comet","Sparkle Ring","Neon Drift",
  "GAZYAVA","VISUALS","GG","Dragon Breath"
 };
 private static final ParticleOptions[] PARTICLES={
  ParticleTypes.END_ROD,ParticleTypes.ENCHANT,ParticleTypes.PORTAL,ParticleTypes.FLAME,
  ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.HEART,ParticleTypes.WITCH,ParticleTypes.HAPPY_VILLAGER,
  ParticleTypes.CRIT,ParticleTypes.CLOUD,ParticleTypes.NOTE,ParticleTypes.SNOWFLAKE,
  ParticleTypes.END_ROD,ParticleTypes.ENCHANT,ParticleTypes.PORTAL,ParticleTypes.CRIT,
  ParticleTypes.WITCH,ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.END_ROD,ParticleTypes.PORTAL,
  ParticleTypes.HAPPY_VILLAGER,ParticleTypes.ENCHANT,ParticleTypes.NOTE,PowerParticleOption.create(ParticleTypes.DRAGON_BREATH,1.0F)
 };
 private TrailsSettings(){}
 public static int style(){return Math.floorMod(PREFS.getInt("style",0),NAMES.length);}
 public static int count(){return NAMES.length;}
 public static String displayName(){return NAMES[style()];}
 public static void cycle(){PREFS.putInt("style",(style()+1)%NAMES.length);}
 public static long interval(){return style()==15?75L:style()==16?90L:32L;}
 public static void spawn(Minecraft mc,double x,double y,double z,double dx,double dy,double dz){
  int mode=style();
  ParticleOptions particle=PARTICLES[mode];
  double backX=-dx*.45, backY=Math.max(-.02,Math.min(.02,-dy*.15)), backZ=-dz*.45;
  if(mode==13||mode==17){
   for(int i=0;i<2;i++){double side=i==0?-.12:.12;mc.level.addParticle(particle,x+side,y+.12,z+side,backX,backY,backZ);}
  } else if(mode==14||mode==18){
   double angle=(System.currentTimeMillis()%1200)/1200.0*Math.PI*2;
   mc.level.addParticle(particle,x+Math.cos(angle)*.24,y+.16,z+Math.sin(angle)*.24,backX,backY,backZ);
   mc.level.addParticle(particle,x-Math.cos(angle)*.24,y+.16,z-Math.sin(angle)*.24,backX,backY,backZ);
  } else if(mode==15){
   if(mc.player!=null && mc.player.tickCount%4==0) mc.level.addParticle(particle,x,y+.04,z,0,.01,0);
  } else if(mode==16||mode==23){
   for(int i=0;i<3;i++)mc.level.addParticle(particle,x+(Math.random()-.5)*.32,y+.12+Math.random()*.35,z+(Math.random()-.5)*.32,backX,backY,backZ);
  } else if(mode==19){
   double side=(Math.random()-.5)*.5;
   mc.level.addParticle(particle,x+side,y+.12,z-side,backX,backY,backZ);
  } else if(mode==20||mode==21||mode==22){
   mc.level.addParticle(particle,x,y+.12,z,backX,backY,backZ);
   if(mc.player!=null && mc.player.tickCount%5==0)mc.level.addParticle(particle,x,y+.35,z,0,.02,0);
  } else {
   mc.level.addParticle(particle,x,y+.12,z,backX,backY,backZ);
   if(mode==5||mode==6||mode==7||mode==10)mc.level.addParticle(particle,x+(Math.random()-.5)*.22,y+.25,z+(Math.random()-.5)*.22,0,.025,0);
  }
 }
}
