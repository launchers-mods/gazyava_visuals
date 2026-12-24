package dev.gazyava.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class VisualsHud {
 private VisualsHud(){}
 public static void register(){
  HudRenderCallback.EVENT.register((graphics,delta)->render(Minecraft.getInstance(),graphics));
 }
 private static void render(Minecraft mc, GuiGraphics g){
  if(mc.player==null||mc.level==null||mc.options.hideGui)return;
  int x=8,y=8;
  if(ModuleManager.isEnabled("HUDCoordinates")){
   String coords=String.format("XYZ: %.1f / %.1f / %.1f",mc.player.getX(),mc.player.getY(),mc.player.getZ());
   draw(g,mc,coords,x,y); y+=12;
  }
  if(ModuleManager.isEnabled("FPSCounter")){
   draw(g,mc,"FPS: "+mc.getFps(),x,y); y+=12;
  }
  if(ModuleManager.isEnabled("HUDArmor")){
   StringBuilder armor=new StringBuilder("Armor: ");
   EquipmentSlot[] slots={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
   for(EquipmentSlot slot:slots){
    ItemStack stack=mc.player.getItemBySlot(slot);
    if(!stack.isEmpty()&&stack.isDamageableItem()){
     int remaining=stack.getMaxDamage()-stack.getDamageValue();
     int percent=(int)(remaining*100.0/stack.getMaxDamage());
     armor.append(percent).append("% ");
    }
   }
   draw(g,mc,armor.toString(),x,y); y+=12;
  }
  if(ModuleManager.isEnabled("HUDEffects")){
   for(var effect:mc.player.getActiveEffects()){
    draw(g,mc,effect.getEffect().value().getDisplayName().getString()+" "+(effect.getAmplifier()+1)+" · "+effect.getDuration()/20+"s",x,y);
    y+=12;
   }
  }
 }
 private static void draw(GuiGraphics g,Minecraft mc,String text,int x,int y){
  g.fill(x-3,y-2,x+mc.font.width(text)+4,y+10,0x990B0E18);
  g.drawString(mc.font,text,x,y,0xFFFFFFFF,false);
 }
}