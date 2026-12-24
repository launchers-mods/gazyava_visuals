package dev.gazyava.visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import java.util.prefs.Preferences;

public final class TrailsSettings {
 private static final Preferences PREFS=Preferences.userRoot().node("gazyava_visuals/trails");
 private static final String[] NAMES={"GAZYAVA","Red Trail"};
 private static final String[] COLOR_NAMES={"Red","Orange","Yellow","Lime","Green","Cyan","Light Blue","Blue","Purple","Magenta","Pink","White","Light Gray","Gray","Brown","Black"};
 private static final float[][] COLORS={
  {.95F,.04F,.08F},{1F,.38F,.03F},{1F,.85F,.05F},{.65F,1F,.05F},
  {.05F,.85F,.18F},{.02F,.9F,.75F},{.15F,.65F,1F},{.08F,.2F,1F},
  {.48F,.12F,1F},{.85F,.08F,1F},{1F,.35F,.68F},{1F,1F,1F},
  {.72F,.75F,.78F},{.35F,.38F,.42F},{.48F,.25F,.1F},{.08F,.08F,.1F}
 };
 private TrailsSettings(){}
 private static int colorIndex(){return Math.floorMod(PREFS.getInt("color",0),COLORS.length);}
 public static int style(){return Math.floorMod(PREFS.getInt("style",0),NAMES.length);}
 public static int count(){return NAMES.length;}
 public static String displayName(){return NAMES[style()];}
 public static String colorName(){return COLOR_NAMES[colorIndex()];}
 public static void cycle(){PREFS.putInt("style",(style()+1)%NAMES.length);}
 public static void cycleColor(){PREFS.putInt("color",(colorIndex()+1)%COLORS.length);}
 public static long interval(){return style()==0?450L:20L;}
 private static ParticleOptions selectedParticle(){
  float[] c=COLORS[colorIndex()];
  int rgb=((int)(c[0]*255.0F)<<16)|((int)(c[1]*255.0F)<<8)|(int)(c[2]*255.0F);
  return new DustParticleOptions(rgb,1.0F);
 }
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
 public static void spawn(Minecraft mc,double x,double y,double z,double dx,double dy,double dz){
  if(style()==0){spawnGazyavaText(mc,x,y,z);return;}
  ParticleOptions particle=selectedParticle();
  // Fill the segment between successive player positions for a continuous colored ribbon.
  for(int i=0;i<=6;i++){
   double t=i/6.0;
   mc.level.addParticle(particle,x-dx*t,y+.035,z-dz*t,0,.002,0);
  }
 }
}
