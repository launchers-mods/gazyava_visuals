package dev.gazyava.visuals.mixin;

import dev.gazyava.visuals.FullBrightSettings;
import dev.gazyava.visuals.ModuleManager;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Inject(method = "pack(II)I", at = @At("RETURN"), cancellable = true)
    private static void gazyava$brightenPackedLight(int block, int sky, CallbackInfoReturnable<Integer> cir) {
        int intensity = ModuleManager.isEnabled("FullBright") ? FullBrightSettings.getIntensity() : 0;
        if (intensity <= 0) return;
        int packed = cir.getReturnValue();
        int oldBlock = (packed >>> 4) & 15;
        int oldSky = (packed >>> 20) & 15;
        int newBlock = oldBlock + (15 - oldBlock) * intensity / 100;
        int newSky = oldSky + (15 - oldSky) * intensity / 100;
        cir.setReturnValue((newBlock << 4) | (newSky << 20));
    }
}