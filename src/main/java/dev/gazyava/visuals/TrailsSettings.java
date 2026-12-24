package dev.gazyava.visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import java.util.prefs.Preferences;

public final class TrailsSettings {
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/trails");
 private static final String[] NAMES={
  "End Rod","Enchant","Portal","Flame","Soul Fire","Hearts","Witch","Happy Villager","Critical","Cloud","Notes","Snow",
  "Purple Comet","Double Helix","Orbit","Footsteps","Magic Burst","Soul Comet","Sparkle Ring","Neon Drift",
  "GAZYAVA","VISUALS","GG","Dragon Breath","Red Trail"
 };
 private static final ParticleOptions[] PARTICLES={
  ParticleTypes.END_ROD,ParticleTypes.ENCHANT,ParticleTypes.PORTAL,ParticleTypes.FLAME,
  ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.HEART,ParticleTypes.WITCH,ParticleTypes.HAPPY_VILLAGER,
  ParticleTypes.CRIT,ParticleTypes.CLOUD,ParticleTypes.NOTE,ParticleTypes.SNOWFLAKE,
  ParticleTypes.END_ROD,ParticleTypes.ENCHANT,ParticleTypes.PORTAL,ParticleTypes.CRIT,
  ParticleTypes.WITCH,ParticleTypes.SOUL_FIRE_FLAME,ParticleTypes.END_ROD,ParticleTypes.PORTAL,
  ParticleTypes.HAPPY_VILLAGER,ParticleTypes.ENCHANT,ParticleTypes.NOTE,PowerParticleOption.create(ParticleTypes.DRAGON_BREATH,1.0F),new DustParticleOptions(0.95F,0.04F,0.08F,1.0F)
 };
 private TrailsSettings(){}
 private static void spawnGazyavaText(Minecraft mc,double x,double y,double z){
  String[] glyphs={
   "01110/10000/10000/10111/10001/10001/01110",
   "00100/01010/10001/11111/10001/10001/10001",
   "11111/00001/00010/00100/01000/10000/11111",
   "10001/10001/01010/00100/00100/00100/00100",
   "00100/01010/10001/11111/10001/10001/10001",
   "10001/10001/10001/10001/10001/01010/00100",
   "00100/01010/10001/11111/10001/10001/10001"
  };
  double pixel=.045,letterGap=.012,totalWidth=7*5*pixel+6*letterGap;
  double startX=x-totalWidth/2.0;
  for(int letter=0;letter<glyphs.length;letter++){
   String[] rows=glyphs[letter].split("/");
   for(int row=0;row<7;row++)for(int col=0;col<5;col++){
    if(rows[row].charAt(col)=='1'){
     double px=startX+letter*(5*pixel+letterGap)+col*pixel;
     double pz=z+(row-3)*pixel;
     mc.level.addParticle(ParticleTypes.END_ROD,px,y+.035,pz,0,0.008,0);
    }
   }
  }
 }

 public static int style(){return Math.floorMod(PREFS.getInt("style",0),NAMES.length);}
 public static int count(){return NAMES.length;}
 public static String displayName(){return NAMES[style()];}
 public static void cycle(){PREFS.putInt("style",(style()+1)%NAMES.length);}
 public static long interval(){return style()==20?450L:style()==24?20L:style()==15?75L:style()==16?90L:32L;}
 public static void spawn(Minecraft mc,double x,double y,double z,double dx,double dy,double dz){
  int mode=style();
  ParticleOptions particle=PARTICLES[mode];
  double backX=-dx*.45, backY=Math.max(-.02,Math.min(.02,-dy*.15)), backZ=-dz*.45;
  if(mode==20){
   spawnGazyavaText(mc,x,y,z);
  } else if(mode==24){
   // Dense red dust points between the previous and current player positions form a continuous-looking ribbon.
   for(int i=0;i<=6;i++){
    double t=i/6.0;
    mc.level.addParticle(particle,x-dx*t,y+.035,z-dz*t,0,.002,0);
   }
  } else if(mode==13||mode==17){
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
