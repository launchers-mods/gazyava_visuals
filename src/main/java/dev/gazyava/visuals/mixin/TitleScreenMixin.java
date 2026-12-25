package dev.gazyava.visuals.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void gazyava$drawBrand(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        int center = mc.getWindow().getGuiScaledWidth() / 2;
        int left = center - 112;
        graphics.fill(left - 1, 7, left + 225, 32, 0xAA9B4DFF);
        graphics.fill(left, 8, left + 224, 31, 0xE90B1020);
        graphics.fill(left, 8, left + 3, 31, 0xFF9B4DFF);
        graphics.drawCenteredString(mc.font, "GAZYAVA VISUALS  |  MINECRAFT 1.21.11", center, 16, 0xFFFFFFFF);
        int buttonLeft = mc.getWindow().getGuiScaledWidth() - 126;
        graphics.fill(buttonLeft - 1, 7, buttonLeft + 117, 32, 0xAA9B4DFF);
        graphics.fill(buttonLeft, 8, buttonLeft + 116, 31, 0xE90B1020);
        graphics.drawCenteredString(mc.font, "VISUALS  [RSHIFT]", buttonLeft + 58, 16, 0xFFFFFFFF);
    }
}
