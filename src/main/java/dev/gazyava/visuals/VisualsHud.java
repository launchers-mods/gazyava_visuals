package dev.gazyava.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class VisualsHud {
 private static long joinedAt=System.currentTimeMillis();
 private static int frame;
 private VisualsHud(){}
 public static void register(){
  HudRenderCallback.EVENT.register((graphics,delta)->render(Minecraft.getInstance(),graphics));
 }
 private static void render(Minecraft mc,GuiGraphics g){
  if(mc.player==null||mc.level==null||mc.options.hideGui)return;
  int x=10,y=10;
  if(ModuleManager.isEnabled("HUDIsland")){
   drawIsland(mc,g);
  }
  if(ModuleManager.isEnabled("HUDCoordinates")){
   String coords=String.format("XYZ  %.1f  /  %.1f  /  %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ());
   drawLine(g,mc,coords,x,y); y+=14;
  }
  if(ModuleManager.isEnabled("FPSCounter")||ModuleManager.isEnabled("HUDIsland")){
   drawLine(g,mc,"FPS  "+mc.getFps(),x,y); y+=14;
  }
  if(ModuleManager.isEnabled("HUDArmor")){
   StringBuilder armor=new StringBuilder("ARMOR  ");
   EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
   for(EquipmentSlot slot:slots){
    ItemStack stack=mc.player.getItemBySlot(slot);
    if(!stack.isEmpty()&&stack.isDamageableItem()){
     int remaining=stack.getMaxDamage()-stack.getDamageValue();
     armor.append((int)(remaining*100.0/stack.getMaxDamage())).append("%  ");
    }
   }
   drawLine(g,mc,armor.toString(),x,y); y+=14;
  }
  if(ModuleManager.isEnabled("HUDEffects")){
   for(var effect:mc.player.getActiveEffects()){
    drawLine(g,mc,effect.getEffect().value().getDisplayName().getString()+" "+(effect.getAmplifier()+1)+"  "+effect.getDuration()/20+"s",x,y);
    y+=14;
   }
  }
 }
 private static void drawIsland(Minecraft mc,GuiGraphics g){
  long now=System.currentTimeMillis();
  float wave=(float)(0.5+0.5*Math.sin(now/380.0));
  int accent=0xFF000000|((int)(145+70*wave)<<16)|((int)(70+45*wave)<<8)|255;
  int right=mc.getWindow().getGuiScaledWidth()-12;
  int top=12,w=166,h=75,left=right-w;
  g.fill(left-2,top-2,right+2,top+h+2,0x443D8BFF);
  g.fill(left,top,right,top+h,0xD90C1220);
  g.fill(left,top,left+3,top+h,accent);
  g.fill(left+9,top+9,right-9,top+10,0x554F5D79);
  g.drawString(mc.font,"G A Z Y A V A",left+10,top+5,0xFFFFFFFF,false);
  g.drawString(mc.font,"ISLAND STATUS",left+10,top+18,0xFFB7C0D4,false);
  String server=mc.getCurrentServer()!=null?mc.getCurrentServer().ip:"Singleplayer";
  if(server.length()>20)server=server.substring(0,19)+"…";
  g.drawString(mc.font,server,left+10,top+31,0xFFE2E8F0,false);
  long seconds=(now-joinedAt)/1000;
  String uptime=String.format("%02d:%02d",seconds/60,seconds%60);
  g.drawString(mc.font,"PLAY  "+uptime,left+10,top+44,0xFFB7C0D4,false);
  int barX=left+10,barY=top+60,barW=w-20;
  g.fill(barX,barY,barX+barW,barY+3,0xFF30394B);
  int fill=(int)(barW*(0.35+0.65*wave));
  g.fill(barX,barY,barX+fill,barY+3,accent);
 }
 private static void drawLine(GuiGraphics g,Minecraft mc,String text,int x,int y){
  int w=mc.font.width(text);
  g.fill(x-4,y-3,x+w+5,y+11,0xA80B1020);
  g.fill(x-4,y-3,x-2,y+11,0xFF9B4DFF);
  g.drawString(mc.font,text,x,y,0xFFF4F6FF,false);
 }
}