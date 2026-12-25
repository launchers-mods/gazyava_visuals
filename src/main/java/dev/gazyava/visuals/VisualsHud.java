package dev.gazyava.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import org.lwjgl.glfw.GLFW;
import java.util.prefs.Preferences;

public final class VisualsHud {
 private static long joinedAt=System.currentTimeMillis();
 private static long startupAt;
 private static boolean startupStarted=false;
 private static boolean startupFinished=false;
 private static double trailX,trailY,trailZ;
 private static long trailAt;
 private static boolean trailPrimed;
 private static net.minecraft.world.entity.LivingEntity lockedTarget;
 private static net.minecraft.world.entity.LivingEntity outlinedTarget;
 private static boolean targetWasGlowing;
 private static final Preferences POS=Preferences.userRoot().node("gazyava_visuals/hud_positions");
 private static int islandX=POS.getInt("islandX",-1),islandY=POS.getInt("islandY",-1),armorX=POS.getInt("armorX",10),armorY=POS.getInt("armorY",-58),infoX=POS.getInt("infoX",10),infoY=POS.getInt("infoY",10),targetX=POS.getInt("targetX",-1),targetY=POS.getInt("targetY",-1);
 private static boolean dragging=false;
 private static String dragged="";
 private static double lastMouseX,lastMouseY;
 private static boolean wasDown=false;
 private static final long[] clickTimes=new long[32]; private static int clickIndex=0; private static boolean lastLeft=false,lastRight=false;
 private VisualsHud(){}
 public static void register(){
  HudRenderCallback.EVENT.register((graphics,delta)->render(Minecraft.getInstance(),graphics));
 }
 public static void tick(Minecraft mc){
  if(mc.player==null||mc.getWindow()==null)return;
  if(!startupStarted){startupAt=System.currentTimeMillis();startupStarted=true;}
  long current=System.currentTimeMillis();
  updateTarget(mc);
  if(ModuleManager.isEnabled("Trails")){
   double px=mc.player.getX(),py=mc.player.getY()+0.12,pz=mc.player.getZ();
   double dx=px-trailX,dy=py-trailY,dz=pz-trailZ;
   if(trailPrimed && dx*dx+dy*dy+dz*dz>0.006 && current-trailAt>=TrailsSettings.interval()){
    TrailsSettings.spawn(mc,px,py,pz,dx,dy,dz);
    trailAt=current;
   }
   trailX=px;trailY=py;trailZ=pz;trailPrimed=true;
  }else{trailPrimed=false;}
  long windowNow=GLFW.glfwGetCurrentContext(); boolean left=GLFW.glfwGetMouseButton(windowNow,GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS; boolean right=GLFW.glfwGetMouseButton(windowNow,GLFW.GLFW_MOUSE_BUTTON_RIGHT)==GLFW.GLFW_PRESS; if((left&&!lastLeft)||(right&&!lastRight))clickTimes[clickIndex++%clickTimes.length]=current; lastLeft=left;lastRight=right;
  boolean chat=mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen;
  long handle=GLFW.glfwGetCurrentContext();
  boolean down=GLFW.glfwGetMouseButton(handle,GLFW.GLFW_MOUSE_BUTTON_LEFT)==GLFW.GLFW_PRESS;
  double sx=mc.getWindow().getGuiScaledWidth()/(double)mc.getWindow().getWidth();
  double sy=mc.getWindow().getGuiScaledHeight()/(double)mc.getWindow().getHeight();
  double mx, my;
  try { double[] px=new double[1],py=new double[1]; GLFW.glfwGetCursorPos(handle,px,py); mx=px[0]*sx;my=py[0]*sy; }
  catch(Exception e){return;}
  if(chat && down && !wasDown){
   dragged=hit(mx,my,mc);
   dragging=!dragged.isEmpty();
   lastMouseX=mx; lastMouseY=my;
  }
  if(dragging&&chat&&down&&wasDown){
   int dx=(int)(mx-lastMouseX),dy=(int)(my-lastMouseY);
   switch(dragged){
    case "island"->{if(islandX<0)islandX=mc.getWindow().getGuiScaledWidth()-150;if(islandY<0)islandY=10;islandX+=dx;islandY+=dy;}
    case "armor"->{armorX+=dx;armorY+=dy;}
    case "info"->{infoX+=dx;infoY+=dy;}
    case "target"->{if(targetX<0)targetX=mc.getWindow().getGuiScaledWidth()-160;if(targetY<0)targetY=54;targetX+=dx;targetY+=dy;}
   }
  }
  if(!down && dragging){POS.putInt("islandX",islandX);POS.putInt("islandY",islandY);POS.putInt("armorX",armorX);POS.putInt("armorY",armorY);POS.putInt("infoX",infoX);POS.putInt("infoY",infoY);POS.putInt("targetX",targetX);POS.putInt("targetY",targetY);dragging=false;}
  int sw=mc.getWindow().getGuiScaledWidth(),sh=mc.getWindow().getGuiScaledHeight();
  if(islandX>=0)islandX=clamp(islandX,0,Math.max(0,sw-138)); if(islandY>=0)islandY=clamp(islandY,0,Math.max(0,sh-43));
  armorX=clamp(armorX,0,Math.max(0,sw-140)); if(armorY>=0)armorY=clamp(armorY,0,Math.max(0,sh-43));
  infoX=clamp(infoX,0,Math.max(0,sw-220)); infoY=clamp(infoY,0,Math.max(0,sh-60));
  if(targetX>=0)targetX=clamp(targetX,0,Math.max(0,sw-158));if(targetY>=0)targetY=clamp(targetY,0,Math.max(0,sh-60));
  lastMouseX=mx;lastMouseY=my;wasDown=down;
 }
 private static void drawScaled(Minecraft mc,GuiGraphics g,String module,Runnable draw){float scale=HudStyleSettings.scale(module)/100.0F;g.pose().pushMatrix();g.pose().scale(scale,scale);draw.run();g.pose().popMatrix();}
 private static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
 private static String hit(double mx,double my,Minecraft mc){
  int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();
  int ix=islandX<0?w-150:islandX,iy=islandY<0?10:islandY;
  if(ModuleManager.isEnabled("HUDIsland")&&mx>=ix&&mx<=ix+138&&my>=iy&&my<=iy+43)return "island";
  int ax=armorX,ay=armorY<0?h+armorY:armorY;
  if(ModuleManager.isEnabled("HUDArmor")&&mx>=ax&&mx<=ax+140&&my>=ay&&my<=ay+44)return "armor";
  if(mx>=infoX&&mx<=infoX+220&&my>=infoY&&my<=infoY+60)return "info";
  int tx=targetX<0?w-160:targetX,ty=targetY<0?54:targetY;
  if(ModuleManager.isEnabled("HUDTarget")&&lockedTarget!=null&&mx>=tx&&mx<=tx+158&&my>=ty&&my<=ty+60)return "target";
  return "";
 }
 private static void render(Minecraft mc,GuiGraphics g){
  if(mc.player==null||mc.level==null)return;
  if(!mc.options.hideGui){
  int x=infoX,y=infoY;
  if(ModuleManager.isEnabled("HUDIsland"))drawScaled(mc,g,"HUDIsland",()->drawIsland(mc,g));
  if(ModuleManager.isEnabled("HUDCoordinates")){drawLine(g,mc,"HUDCoordinates",String.format("XYZ  %.1f / %.1f / %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ()),x,y);y+=14;}
  if(ModuleManager.isEnabled("FPSCounter")){drawLine(g,mc,"FPSCounter","FPS  "+mc.getFps(),x,y);y+=14;}
  if(ModuleManager.isEnabled("HUDArmor"))drawScaled(mc,g,"HUDArmor",()->drawArmor(mc,g));
  if(ModuleManager.isEnabled("HUDEffects"))for(var effect:mc.player.getActiveEffects()){
   drawLine(g,mc,"HUDEffects",effect.getEffect().value().getDisplayName().getString()+" "+(effect.getAmplifier()+1)+"  "+effect.getDuration()/20+"s",x,y);y+=14;
  }
  if(ModuleManager.isEnabled("HUDKeyStrokes")||ModuleManager.isEnabled("Keystrokes")){int drawX=x,drawY=y;drawScaled(mc,g,ModuleManager.isEnabled("HUDKeyStrokes")?"HUDKeyStrokes":"Keystrokes",()->drawKeystrokes(mc,g,drawX,drawY));y+=56;}
  if(ModuleManager.isEnabled("HUDKeyBinds")){for(String module:new String[]{"FullBright","HUDIsland","HUDArmor","HUDCoordinates","HUDEffects","FPSCounter","HUDKeyStrokes","HUDInventory","HUDTarget","HUDTotems","HUDCooldowns","CPSCounter","Weather","Trails","HUDCompass","HUDSpeed","HUDDirection"})if(ModuleManager.isEnabled(module)&&BindManager.get(module)!=0){drawLine(g,mc,"HUDKeyBinds",module+" ["+BindManager.keyName(BindManager.get(module))+"]",x,y);y+=14;}}
  if(ModuleManager.isEnabled("CPSCounter")){int cps=0;for(long t:clickTimes)if(System.currentTimeMillis()-t<1000)cps++;drawLine(g,mc,"CPSCounter","CPS  "+cps,x,y);y+=14;}
  if(ModuleManager.isEnabled("HUDInventory")){int drawX=x,drawY=y;drawScaled(mc,g,"HUDInventory",()->drawInventory(mc,g,drawX,drawY));y+=82;}
  if(ModuleManager.isEnabled("HUDTarget") && lockedTarget!=null){ drawScaled(mc,g,"HUDTarget",()->drawTargetCard(mc,g,lockedTarget)); }
  if(ModuleManager.isEnabled("Weather")){drawLine(g,mc,"Weather",mc.level.isRaining()?"Weather  Rain":"Weather  Clear",x,y);y+=14;}
  if(ModuleManager.isEnabled("HUDSpeed")){
   double speed=Math.sqrt(mc.player.getDeltaMovement().x*mc.player.getDeltaMovement().x+mc.player.getDeltaMovement().z*mc.player.getDeltaMovement().z)*20.0;
   drawLine(g,mc,"HUDSpeed",String.format(java.util.Locale.ROOT,"SPEED  %.2f m/s",speed),x,y);y+=14;
  }
  if(ModuleManager.isEnabled("HUDCompass")){
   float yaw=(mc.player.getYRot()%360+360)%360;
   String[] dirs={"S","SW","W","NW","N","NE","E","SE"};
   drawLine(g,mc,"HUDCompass",String.format(java.util.Locale.ROOT,"COMPASS  %s  %.0f°",dirs[Math.round(yaw/45f)%8],yaw),x,y);y+=14;
  }
  if(ModuleManager.isEnabled("HUDDirection")){
   drawLine(g,mc,"HUDDirection","FACING  "+mc.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT),x,y);y+=14;
  }
  if(ModuleManager.isEnabled("HUDCooldowns")){ItemStack held=mc.player.getMainHandItem();if(!held.isEmpty()){float cooldown=mc.player.getCooldowns().getCooldownPercent(held,1.0F);drawLine(g,mc,"HUDCooldowns","Cooldown  "+(int)(cooldown*100)+"%",x,y);y+=14;}}
  if(ModuleManager.isEnabled("HUDTotems")){
   int count=0;for(ItemStack stack:mc.player.getInventory().getNonEquipmentItems())if(stack.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING))count+=stack.getCount();
   drawLine(g,mc,"HUDTotems","Totems  "+count,x,y);
  }
  if(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen){
   g.drawString(mc.font,"Перетаскивай HUD мышью · отпусти для фиксации",8,mc.getWindow().getGuiScaledHeight()-14,0xFFBFC6D8,false);
  }
  }
  drawStartup(mc,g);
 }

 private static void updateTarget(Minecraft mc){
  if(mc.level==null||mc.player==null){clearOutline();lockedTarget=null;return;}
  if((ModuleManager.isEnabled("HUDTarget")||ModuleManager.isEnabled("TargetESP"))
      && mc.crosshairPickEntity instanceof net.minecraft.world.entity.LivingEntity candidate
      && candidate!=mc.player && candidate.isAlive()) lockedTarget=candidate;
  if(lockedTarget!=null && (!lockedTarget.isAlive()||lockedTarget.isRemoved())) lockedTarget=null;
  if(ModuleManager.isEnabled("TargetESP") && lockedTarget!=null && mc.player.hasLineOfSight(lockedTarget)){
   if(outlinedTarget!=lockedTarget){clearOutline();outlinedTarget=lockedTarget;targetWasGlowing=outlinedTarget.hasGlowingTag();}
   if(!outlinedTarget.hasGlowingTag())outlinedTarget.setGlowingTag(true);
  }else clearOutline();
 }
 private static void clearOutline(){
  if(outlinedTarget!=null){if(!targetWasGlowing)outlinedTarget.setGlowingTag(false);outlinedTarget=null;targetWasGlowing=false;}
 }
 private static void drawTargetCard(Minecraft mc,GuiGraphics g,net.minecraft.world.entity.LivingEntity target){
  int sw=mc.getWindow().getGuiScaledWidth();
  int x=targetX<0?sw-160:targetX,y=targetY<0?54:targetY;
  float scale=HudStyleSettings.scale("HUDTarget")/100.0F;
  float max=Math.max(1.0F,target.getMaxHealth()),health=Math.max(0.0F,Math.min(1.0F,target.getHealth()/max));
  int hpColor=health>.6F?0xFF55D98A:health>.3F?0xFFFFC857:0xFFFF5B6E;
  g.pose().pushMatrix();g.pose().translate(x,y);g.pose().scale(scale,scale);
  int w=154,h=56;
  g.fill(-2,-2,w+2,h+2,0x553F1B70);
  g.fill(0,0,w,h,0xE90B1020);
  g.fill(0,0,w,2,0xFF9B4DFF);
  g.fill(0,0,3,h,0xFF9B4DFF);
  g.drawString(mc.font,"TARGET",9,6,0xFFB88BFF,false);
  String extra=target.getArmorValue()+" ARM  ·  "+String.format(java.util.Locale.ROOT,"%.1fm",mc.player.distanceTo(target));
  g.drawString(mc.font,extra,w-mc.font.width(extra)-8,6,0xFF9AA1B5,false);
  String name=target.getName().getString();if(name.length()>17)name=name.substring(0,16)+"…";
  g.drawString(mc.font,name,9,18,0xFFF7F2FF,false);
  g.drawString(mc.font,String.format(java.util.Locale.ROOT,"%.1f / %.1f HP",target.getHealth(),max),9,31,hpColor,false);
  int bx=9,by=44,bw=w-18;g.fill(bx,by,bx+bw,by+5,0xFF303747);g.fill(bx,by,bx+(int)(bw*health),by+5,hpColor);
  g.pose().popMatrix();
 }

 private static void drawStartup(Minecraft mc,GuiGraphics g){
  if(!startupStarted||startupFinished)return;
  long elapsed=System.currentTimeMillis()-startupAt;
  final long duration=3200L;
  if(elapsed>=duration){startupFinished=true;return;}
  float t=elapsed/(float)duration;
  float fade=Math.min(1.0F,Math.min(elapsed/420.0F,(duration-elapsed)/650.0F));
  fade=Math.max(0.0F,fade);
  int alpha=(int)(fade*220);
  int textAlpha=(int)(fade*255);
  int sw=mc.getWindow().getGuiScaledWidth(),sh=mc.getWindow().getGuiScaledHeight();
  int panelW=Math.min(330,sw-32),panelH=92;
  int left=(sw-panelW)/2,top=(int)(sh/2.0-panelH/2.0+(1.0F-fade)*18.0F);
  g.fill(0,0,sw,sh,(int)(fade*65)<<24);
  g.fill(left-2,top-2,left+panelW+2,top+panelH+2,(alpha/4<<24)|0x6A2AB5);
  g.fill(left,top,left+panelW,top+panelH,(alpha<<24)|0x0B1020);
  g.fill(left,top,left+panelW,top+2,(textAlpha<<24)|0x9B4DFF);
  g.fill(left,top+panelH-2,left+(int)(panelW*Math.min(1.0F,elapsed/2400.0F)),top+panelH,(textAlpha<<24)|0xB66CFF);
  g.drawCenteredString(mc.font,"G A Z Y A V A",sw/2,top+23,(textAlpha<<24)|0xFFFFFF);
  g.drawCenteredString(mc.font,"V I S U A L S   ·   CLIENT LOADED",sw/2,top+43,(textAlpha<<24)|0xCDB4F2);
  g.drawCenteredString(mc.font,"WELCOME BACK",sw/2,top+64,(textAlpha<<24)|0x9B8EAE);
 }
 private static void drawKeystrokes(Minecraft mc,GuiGraphics g,int x,int y){long w=GLFW.glfwGetCurrentContext();int[] keys={GLFW.GLFW_KEY_W,GLFW.GLFW_KEY_A,GLFW.GLFW_KEY_S,GLFW.GLFW_KEY_D};String[] labels={"W","A","S","D"};for(int i=0;i<4;i++){int px=x+(i==0?18:(i==1?0:i==2?18:36)),py=y+(i==0?0:18);boolean down=GLFW.glfwGetKey(w,keys[i])==GLFW.GLFW_PRESS;g.fill(px,py,px+16,py+16,down?0xFF9B4DFF:0xCC151B2A);g.drawCenteredString(mc.font,labels[i],px+8,py+4,0xFFFFFFFF);}int by=y+38;boolean space=GLFW.glfwGetKey(w,GLFW.GLFW_KEY_SPACE)==GLFW.GLFW_PRESS;g.fill(x,by,x+54,by+13,space?0xFF9B4DFF:0xCC151B2A);g.drawCenteredString(mc.font,"SPACE",x+27,by+3,0xFFFFFFFF);g.fill(x+60,by,x+96,by+13,lastLeft?0xFF9B4DFF:0xCC151B2A);g.drawCenteredString(mc.font,"LMB",x+78,by+3,0xFFFFFFFF);g.fill(x+100,by,x+136,by+13,lastRight?0xFF9B4DFF:0xCC151B2A);g.drawCenteredString(mc.font,"RMB",x+118,by+3,0xFFFFFFFF);}
 private static void drawInventory(Minecraft mc,GuiGraphics g,int x,int y){g.fill(x-3,y-3,x+182,y+78,0xB90B1020);for(int row=0;row<4;row++)for(int col=0;col<9;col++){int index=row==3?col:9+row*9+col;ItemStack stack=mc.player.getInventory().getItem(index);int sx=x+col*20,sy=y+row*19;if(!stack.isEmpty()){g.renderItem(stack,sx,sy);g.renderItemDecorations(mc.font,stack,sx,sy);}}}
 private static void drawArmor(Minecraft mc,GuiGraphics g){
  int x=armorX,y=armorY<0?mc.getWindow().getGuiScaledHeight()+armorY:armorY,w=140,h=43;
  int alpha=HudStyleSettings.opacity("HUDArmor");g.fill(x-2,y-2,x+w,y+h,(alpha*185/100<<24)|0x0B1020);g.fill(x-2,y-2,x,y+h,(alpha*255/100<<24)|0x9B4DFF);
  EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
  for(int i=0;i<4;i++){ItemStack stack=mc.player.getItemBySlot(slots[i]);int sx=x+5+i*34;
   if(!stack.isEmpty()){g.renderItem(stack,sx,y+1);g.renderItemDecorations(mc.font,stack,sx,y+1);}
   else{g.fill(sx+4,y+7,sx+20,y+23,0x553C465A);g.drawCenteredString(mc.font,"·",sx+12,y+10,0xFF788196);}
   if(!stack.isEmpty()&&stack.isDamageableItem()){float q=(stack.getMaxDamage()-stack.getDamageValue())/(float)stack.getMaxDamage();int color=q>.5f?0xFF55D98A:q>.2f?0xFFFFC857:0xFFFF5B6E;g.fill(sx,y+29,sx+24,y+32,0xFF303746);g.fill(sx,y+29,sx+(int)(24*q),y+32,color);g.drawCenteredString(mc.font,(int)(q*100)+"%",sx+12,y+33,0xFFE7EAF2);}
   else g.drawCenteredString(mc.font,stack.isEmpty()?"—":"100%",sx+12,y+33,0xFFE7EAF2);
  }
 }
 private static void drawIsland(Minecraft mc,GuiGraphics g){
  int accent=0xFFB66CFF;
  int left=islandX<0?mc.getWindow().getGuiScaledWidth()-150:islandX,top=islandY<0?10:islandY,w=138,h=43;
  int alpha=HudStyleSettings.opacity("HUDIsland");g.fill(left-2,top-2,left+w+2,top+h+2,(alpha*200/100<<24)|0x090C14);g.fill(left-2,top-2,left+w+2,top-1,(alpha*255/100<<24)|0x9B4DFF);g.fill(left,top,left+3,top+h,(alpha*255/100<<24)|(accent&0xFFFFFF));
  g.drawString(mc.font,"SESSION",left+8,top+5,0xFFB88BFF,false);
  g.drawString(mc.font,"FPS "+mc.getFps()+"  ·  "+(mc.getCurrentServer()!=null?"ONLINE":"LOCAL"),left+8,top+19,0xFFF0ECF8,false);
  int bx=left+8,by=top+34,bw=w-16;g.fill(bx,by,bx+bw,by+2,0xFF30394B);g.fill(bx,by,bx+(int)(bw*.72),by+2,accent);
 }
 private static void drawLine(GuiGraphics g,Minecraft mc,String module,String text,int x,int y){float scale=HudStyleSettings.scale(module)/100.0F;int opacity=HudStyleSettings.opacity(module);g.pose().pushMatrix();g.pose().translate((float)x,(float)y);g.pose().scale(scale,scale);int w=mc.font.width(text);g.fill(-5,-4,w+7,13,(opacity*205/100<<24)|0x090C14);g.fill(-5,-4,-3,13,(opacity*255/100<<24)|0x9B4DFF);g.drawString(mc.font,text,2,-1,(opacity*255/100<<24)|0xFFF4F1FA,false);g.pose().popMatrix();}
}