package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true)
    private void xRaySpyglass_filterEntity(
        Entity entity,
        Frustum frustum,
        double x,
        double y,
        double z,
        float partialTick,
        long gameTime,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (XRaySpyglassClientMod.isClassicXRayActive()
                && !XRaySpyglassConfig.getInstance().showEntities
                && entity != Minecraft.getInstance().player) {
            cir.setReturnValue(false);
        }
    }
}
