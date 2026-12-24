package dev.gazyava.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class VisualsHud {
 private static long joinedAt=System.currentTimeMillis();
 private VisualsHud(){}
 public static void register(){
  HudRenderCallback.EVENT.register((graphics,delta)->render(Minecraft.getInstance(),graphics));
 }
 private static void render(Minecraft mc,GuiGraphics g){
  if(mc.player==null||mc.level==null||mc.options.hideGui)return;
  int x=10,y=10;
  if(ModuleManager.isEnabled("HUDIsland")) drawIsland(mc,g);
  if(ModuleManager.isEnabled("HUDCoordinates")){
   drawLine(g,mc,String.format("XYZ  %.1f / %.1f / %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ()),x,y); y+=14;
  }
  if(ModuleManager.isEnabled("FPSCounter")||ModuleManager.isEnabled("HUDIsland")){
   drawLine(g,mc,"FPS  "+mc.getFps(),x,y); y+=14;
  }
  if(ModuleManager.isEnabled("HUDArmor")) drawArmor(mc,g);
  if(ModuleManager.isEnabled("HUDEffects")){
   for(var effect:mc.player.getActiveEffects()){
    drawLine(g,mc,effect.getEffect().value().getDisplayName().getString()+" "+(effect.getAmplifier()+1)+"  "+effect.getDuration()/20+"s",x,y);
    y+=14;
   }
  }
 }
 private static void drawArmor(Minecraft mc,GuiGraphics g){
  int w=142,h=42,x=10,y=mc.getWindow().getGuiScaledHeight()-58;
  g.fill(x-2,y-2,x+w,y+h,0xB90B1020);
  g.fill(x-2,y-2,x,y+h,0xFF9B4DFF);
  EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
  int index=0;
  for(EquipmentSlot slot:slots){
   ItemStack stack=mc.player.getItemBySlot(slot);
   int sx=x+5+index*34;
   if(!stack.isEmpty()){
    g.renderItem(stack,sx,y+1);
    g.renderItemDecorations(mc.font,stack,sx,y+1);
    if(stack.isDamageableItem()){
     int max=stack.getMaxDamage(),remaining=max-stack.getDamageValue();
     float ratio=remaining/(float)max;
     int barWidth=24;
     g.fill(sx,y+29,sx+barWidth,y+32,0xFF303746);
     int color=ratio>0.5f?0xFF55D98A:ratio>0.2f?0xFFFFC857:0xFFFF5B6E;
     g.fill(sx,y+29,sx+(int)(barWidth*ratio),y+32,color);
     g.drawCenteredString(mc.font,(int)(ratio*100)+"%",sx+12,y+33,0xFFE7EAF2);
    }else{
     g.drawCenteredString(mc.font,"—",sx+12,y+33,0xFF858DA0);
    }
   }else{
    g.fill(sx+4,y+7,sx+20,y+23,0x553C465A);
    g.drawCenteredString(mc.font,"·",sx+12,y+10,0xFF788196);
    g.drawCenteredString(mc.font,"—",sx+12,y+33,0xFF858DA0);
   }
   index++;
  }
 }
 private static void drawIsland(Minecraft mc,GuiGraphics g){
  long now=System.currentTimeMillis();
  float wave=(float)(0.5+0.5*Math.sin(now/380.0));
  int accent=0xFF000000|((int)(145+70*wave)<<16)|((int)(70+45*wave)<<8)|255;
  int right=mc.getWindow().getGuiScaledWidth()-12,top=12,w=166,h=75,left=right-w;
  g.fill(left-2,top-2,right+2,top+h+2,0x443D8BFF);
  g.fill(left,top,right,top+h,0xD90C1220);
  g.fill(left,top,left+3,top+h,accent);
  g.drawString(mc.font,"G A Z Y A V A",left+10,top+5,0xFFFFFFFF,false);
  g.drawString(mc.font,"ISLAND STATUS",left+10,top+18,0xFFB7C0D4,false);
  String server=mc.getCurrentServer()!=null?mc.getCurrentServer().ip:"Singleplayer";
  if(server.length()>20)server=server.substring(0,19)+"…";
  g.drawString(mc.font,server,left+10,top+31,0xFFE2E8F0,false);
  long seconds=(now-joinedAt)/1000;
  g.drawString(mc.font,String.format("PLAY  %02d:%02d",seconds/60,seconds%60),left+10,top+44,0xFFB7C0D4,false);
  int bx=left+10,by=top+60,bw=w-20;
  g.fill(bx,by,bx+bw,by+3,0xFF30394B);
  g.fill(bx,by,bx+(int)(bw*(0.35+0.65*wave)),by+3,accent);
 }
 private static void drawLine(GuiGraphics g,Minecraft mc,String text,int x,int y){
  int w=mc.font.width(text);
  g.fill(x-4,y-3,x+w+5,y+11,0xA80B1020);
  g.fill(x-4,y-3,x-2,y+11,0xFF9B4DFF);
  g.drawString(mc.font,text,x,y,0xFFF4F6FF,false);
 }
}
